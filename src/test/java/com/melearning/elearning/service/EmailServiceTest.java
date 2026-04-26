package com.melearning.elearning.service;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(emailService, "fromEmail", "noreply@melearning.hu");
        ReflectionTestUtils.setField(emailService, "baseUrl", "http://localhost:8080");

        MimeMessage mimeMessage = new MimeMessage((Session) null);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    @Test
    void sendUsernameChangeEmail_ShouldCallMailSender() {
        emailService.sendUsernameChangeEmail("teszt@example.com", "János", "uj_username");

        verify(mailSender, times(1)).send(any(MimeMessage.class));
    }

    @Test
    void sendPasswordChangeEmail_ShouldCallMailSender() {
        emailService.sendPasswordChangeEmail("teszt@example.com", "János");
        verify(mailSender, times(1)).send(any(MimeMessage.class));
    }
}