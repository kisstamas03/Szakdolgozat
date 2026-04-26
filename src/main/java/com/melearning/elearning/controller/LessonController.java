package com.melearning.elearning.controller;

import com.melearning.elearning.model.Course;
import com.melearning.elearning.model.Lesson;
import com.melearning.elearning.service.CourseService;
import com.melearning.elearning.service.LessonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
    @RequestMapping("/lessons")
    public class LessonController {
        @Autowired
        private LessonService lessonService;
        @Autowired
        private CourseService courseService;

        @PostMapping("/create")
        public String createLesson(@RequestParam Long courseId, @ModelAttribute Lesson lesson) {
            Course course = courseService.getCourseById(courseId)
                    .orElseThrow(() -> new IllegalArgumentException("Érvénytelen kurzus azonosító: " + courseId));

            lesson.setCourse(course);
            lessonService.save(lesson);

            return "redirect:/courses/" + courseId + "/manage";
        }
    }


