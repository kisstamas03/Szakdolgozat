package com.melearning.elearning.controller;

import com.melearning.elearning.config.SecurityConfig;
import com.melearning.elearning.model.*;
import com.melearning.elearning.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseController.class)
@Import(SecurityConfig.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private CourseService courseService;
    @MockitoBean private PresentationService presentationService;
    @MockitoBean private UserService userService;
    @MockitoBean private QuizService quizService;
    @MockitoBean private LessonService lessonService;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;

    private Course publicCourse;
    private User studentUser;
    private User instructorUser;

    @BeforeEach
    void setUp() {
        instructorUser = new User();
        instructorUser.setId(1L);
        instructorUser.setUsername("oktato");
        instructorUser.setRole(Role.INSTRUCTOR);

        studentUser = new User();
        studentUser.setId(2L);
        studentUser.setUsername("diak");
        studentUser.setRole(Role.STUDENT);

        publicCourse = new Course();
        publicCourse.setId(10L);
        publicCourse.setTitle("Java Alapok");
        publicCourse.setIsPublic(true);
        publicCourse.setInstructor(instructorUser);
        publicCourse.setEnrolledUsers(new HashSet<>());
    }

    @Test
    @WithAnonymousUser
    void listCourses_UnauthenticatedUser_ShouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/courses"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "oktato", roles = "INSTRUCTOR")
    void listCourses_AsInstructor_ShouldReturnOwnCourses() throws Exception {
        when(userService.getUserByUsername("oktato")).thenReturn(Optional.of(instructorUser));
        when(courseService.getCoursesByInstructor(instructorUser)).thenReturn(List.of(publicCourse));

        mockMvc.perform(get("/courses"))
                .andExpect(status().isOk())
                .andExpect(view().name("courses/list"))
                .andExpect(model().attributeExists("courses"));
    }

    @Test
    @WithMockUser(username = "diak", roles = "STUDENT")
    void viewCourse_NotFound_ShouldRedirectToCourses() throws Exception {
        when(courseService.getCourseById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/courses/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/courses"));
    }

    @Test
    @WithMockUser(username = "diak", roles = "STUDENT")
    void viewCourse_PublicCourse_ShouldReturnViewPage() throws Exception {
        when(userService.getUserByUsername("diak")).thenReturn(Optional.of(studentUser));
        when(courseService.getCourseById(10L)).thenReturn(Optional.of(publicCourse));
        when(presentationService.getPresentationsByCourse(publicCourse)).thenReturn(new ArrayList<Presentation>());
        when(quizService.getQuizzesByCourse(publicCourse)).thenReturn(new ArrayList<Quiz>());
        when(lessonService.findByCourseId(10L)).thenReturn(new ArrayList<Lesson>());

        mockMvc.perform(get("/courses/10"))
                .andExpect(status().isOk())
                .andExpect(view().name("courses/view"))
                .andExpect(model().attributeExists("lessons"))
                .andExpect(model().attributeExists("presentations"));
    }

    @Test
    @WithMockUser(username = "diak", roles = "STUDENT")
    void enrollInCourse_AsStudent_ShouldEnrollAndRedirect() throws Exception {
        when(userService.getUserByUsername("diak")).thenReturn(Optional.of(studentUser));
        when(courseService.getCourseById(10L)).thenReturn(Optional.of(publicCourse));

        mockMvc.perform(post("/courses/10/enroll").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/courses/10"));
    }

    @Test
    @WithMockUser(username = "diak", roles = "STUDENT")
    void deleteCourse_AsStudent_ShouldFailWithPermissionError() throws Exception {
        mockMvc.perform(post("/courses/10/delete").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "oktato", roles = "INSTRUCTOR")
    void deleteCourse_AsOwner_ShouldSucceed() throws Exception {
        when(userService.getUserByUsername("oktato")).thenReturn(Optional.of(instructorUser));
        when(courseService.getCourseById(10L)).thenReturn(Optional.of(publicCourse));

        mockMvc.perform(post("/courses/10/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("success"))
                .andExpect(redirectedUrl("/courses"));
    }
}