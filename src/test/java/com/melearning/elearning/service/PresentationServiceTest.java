package com.melearning.elearning.service;

import com.melearning.elearning.model.Course;
import com.melearning.elearning.model.Lesson;
import com.melearning.elearning.model.Presentation;
import com.melearning.elearning.repository.PresentationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PresentationServiceTest {

    @Mock
    private PresentationRepository presentationRepository;

    @InjectMocks
    private PresentationService presentationService;

    private Course testCourse;
    private Presentation testPresentation;
    private Lesson testLesson;

    @BeforeEach
    void setUp() {
        testCourse = new Course();
        testCourse.setId(1L);

        testLesson = new Lesson();
        testLesson.setId(5L);
        testLesson.setTitle("Teszt Lecke");

        testPresentation = new Presentation();
        testPresentation.setId(1L);
        testPresentation.setFileName("anyag.pdf");
        testPresentation.setCourse(testCourse);
    }

    @Test
    void getPresentationsByCourse_ShouldReturnOrderedList() {
        when(presentationRepository.findByCourseOrderByOrderIndex(testCourse))
                .thenReturn(List.of(testPresentation));

        List<Presentation> results = presentationService.getPresentationsByCourse(testCourse);

        assertEquals(1, results.size());
        assertEquals("anyag.pdf", results.get(0).getFileName());
    }

    @Test
    void deletePresentation_ShouldCallRepositoryDelete() {
        presentationService.deletePresentation(1L);
        verify(presentationRepository, times(1)).deleteById(1L);
    }

    @Test
    void processAndSavePresentation_WithPdfFile_NoLesson_ShouldSaveSuccessfully() throws Exception {
        MockMultipartFile mockFile = new MockMultipartFile(
                "file",
                "teszt_anyag.pdf",
                "application/pdf",
                "dummy pdf content".getBytes()
        );

        when(presentationRepository.save(any(Presentation.class))).thenAnswer(invocation -> {
            Presentation p = invocation.getArgument(0);
            p.setId(10L);
            return p;
        });

        Presentation saved = presentationService.processAndSavePresentation(mockFile, testCourse, null, 1);

        assertNotNull(saved);
        assertEquals("teszt_anyag.pdf", saved.getFileName());
        assertEquals("application/pdf", saved.getContentType());
        assertNull(saved.getLesson());
        assertEquals(1, saved.getOrderIndex());
        verify(presentationRepository, times(1)).save(any(Presentation.class));
    }

    @Test
    void processAndSavePresentation_WithLesson_ShouldBindLesson() throws Exception {
        MockMultipartFile mockFile = new MockMultipartFile(
                "file",
                "lecke_anyag.pdf",
                "application/pdf",
                "content".getBytes()
        );

        when(presentationRepository.save(any(Presentation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Presentation saved = presentationService.processAndSavePresentation(mockFile, testCourse, testLesson, 2);

        assertNotNull(saved);
        assertNotNull(saved.getLesson());
        assertEquals(5L, saved.getLesson().getId());
    }
}