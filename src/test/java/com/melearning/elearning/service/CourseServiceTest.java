package com.melearning.elearning.service;

import com.melearning.elearning.model.Course;
import com.melearning.elearning.model.User;
import com.melearning.elearning.repository.CourseRepository;
import com.melearning.elearning.repository.PresentationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private PresentationRepository presentationRepository;

    @InjectMocks
    private CourseService courseService;

    private Course testCourse;
    private User testUser;

    @BeforeEach
    void setUp() {
        testCourse = new Course();
        testCourse.setId(1L);
        testCourse.setTitle("Teszt Kurzus");
        testCourse.setIsPublic(true);


        testCourse.setEnrolledUsers(new HashSet<>());

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("diak1");
    }

    @Test
    void getAllCourses_ShouldReturnListOfCourses() {
        when(courseRepository.findAll()).thenReturn(List.of(testCourse));

        List<Course> result = courseService.getAllCourses();

        assertEquals(1, result.size());
        assertEquals("Teszt Kurzus", result.get(0).getTitle());
        verify(courseRepository, times(1)).findAll();
    }

    @Test
    void getCourseById_WhenCourseExists_ShouldReturnCourse() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(testCourse));

        Optional<Course> result = courseService.getCourseById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void saveCourse_ShouldReturnSavedCourse() {
        when(courseRepository.save(testCourse)).thenReturn(testCourse);

        Course saved = courseService.saveCourse(testCourse);

        assertNotNull(saved);
        assertEquals("Teszt Kurzus", saved.getTitle());
    }

    @Test
    void deleteCourse_ShouldDeletePresentationsFirst_ThenCourse() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(testCourse));

        courseService.deleteCourse(1L);

        verify(presentationRepository, times(1)).deleteByCourse(testCourse);
        verify(courseRepository, times(1)).deleteById(1L);
    }

    @Test
    void enrollUser_ShouldAddUserToCourse_AndSave() {
        courseService.enrollUser(testCourse, testUser);

        assertTrue(testCourse.getEnrolledUsers().contains(testUser));
        verify(courseRepository, times(1)).save(testCourse);
    }

    @Test
    void unenrollUser_ShouldRemoveUserFromCourse_AndSave() {
        testCourse.getEnrolledUsers().add(testUser);

        courseService.unenrollUser(testCourse, testUser);

        assertFalse(testCourse.getEnrolledUsers().contains(testUser));
        verify(courseRepository, times(1)).save(testCourse);
    }
}