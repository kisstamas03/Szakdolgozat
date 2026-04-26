package com.melearning.elearning.service;

import com.melearning.elearning.model.Course;
import com.melearning.elearning.model.Question;
import com.melearning.elearning.model.Quiz;
import com.melearning.elearning.repository.QuizRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    private QuizRepository quizRepository;

    @InjectMocks
    private QuizService quizService;

    private Quiz testQuiz;
    private Course testCourse;

    @BeforeEach
    void setUp() {
        testCourse = new Course();
        testCourse.setId(1L);

        testQuiz = new Quiz();
        testQuiz.setId(1L);
        testQuiz.setTitle("Java Alapok Kvíz");
        testQuiz.setCourse(testCourse);
    }

    @Test
    void saveQuiz_ShouldSetBidirectionalRelationship_AndSave() {
        Question question = new Question();
        question.setText("Mi a Java?");

        List<Question> questions = new ArrayList<>();
        questions.add(question);
        testQuiz.setQuestions(questions);

        when(quizRepository.save(testQuiz)).thenReturn(testQuiz);

        Quiz savedQuiz = quizService.saveQuiz(testQuiz);

        assertEquals(testQuiz, savedQuiz.getQuestions().get(0).getQuiz());
        verify(quizRepository, times(1)).save(testQuiz);
    }

    @Test
    void getQuizzesByCourse_ShouldReturnQuizList() {
        when(quizRepository.findByCourse(testCourse)).thenReturn(List.of(testQuiz));

        List<Quiz> quizzes = quizService.getQuizzesByCourse(testCourse);

        assertEquals(1, quizzes.size());
        assertEquals("Java Alapok Kvíz", quizzes.get(0).getTitle());
    }

    @Test
    void deleteQuiz_ShouldCallRepositoryDelete() {
        quizService.deleteQuiz(1L);
        verify(quizRepository, times(1)).deleteById(1L);
    }
}