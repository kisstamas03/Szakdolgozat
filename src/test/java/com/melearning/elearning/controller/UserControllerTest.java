package com.melearning.elearning.controller;

import com.melearning.elearning.model.User;
import com.melearning.elearning.service.EmailService;
import com.melearning.elearning.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock private UserService userService;
    @Mock private EmailService emailService;
    @Mock private PasswordEncoder passwordEncoder;

    @Mock private Authentication auth;
    @Mock private HttpServletRequest request;
    @Mock private HttpSession session;
    @Mock private RedirectAttributes redirectAttributes;

    @InjectMocks
    private UserController userController;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("old_user");
        testUser.setEmail("old@example.com");
        testUser.setFirstName("János");
        testUser.setPassword("encoded_pw");
    }

    @Test
    void updateUsername_WhenChanged_ShouldUpdateAndLogout() {
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn("old_user");
        when(userService.getUserByUsername("old_user")).thenReturn(Optional.of(testUser));
        when(userService.getUserById(1L)).thenReturn(Optional.of(testUser));

        when(request.getSession()).thenReturn(session);
        when(userService.existsByUsername("new_user")).thenReturn(false);

        String result = userController.updateUsername("new_user", auth, redirectAttributes, request);

        verify(userService).updateUser(testUser);
        assertEquals("new_user", testUser.getUsername());


        verify(emailService).sendUsernameChangeEmail("old@example.com", "János", "new_user");

        verify(session).invalidate();

        assertEquals("redirect:/login", result);
    }

    @Test
    void updateEmail_WhenChanged_ShouldUpdateButNOTLogout() {
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn("old_user");
        when(userService.getUserByUsername("old_user")).thenReturn(Optional.of(testUser));
        when(userService.getUserById(1L)).thenReturn(Optional.of(testUser));
        when(userService.existsByEmail("new@example.com")).thenReturn(false);

        String result = userController.updateEmail("new@example.com", auth, redirectAttributes);

        verify(userService).updateUser(testUser);
        assertEquals("new@example.com", testUser.getEmail());

        verify(emailService).sendEmailChangeEmail("new@example.com", "János");

        assertEquals("redirect:/profile", result);
    }

    @Test
    void updatePassword_WithValidData_ShouldUpdateAndLogout() {
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn("old_user");
        when(userService.getUserByUsername("old_user")).thenReturn(Optional.of(testUser));
        when(request.getSession()).thenReturn(session);

        when(passwordEncoder.matches("oldPw123", "encoded_pw")).thenReturn(true);
        when(passwordEncoder.encode("newPw1234")).thenReturn("new_encoded_pw");

        String result = userController.updatePassword("oldPw123", "newPw1234", "newPw1234", auth, redirectAttributes, request);

        assertEquals("new_encoded_pw", testUser.getPassword());
        verify(userService).updateUser(testUser);

        verify(emailService).sendPasswordChangeEmail("old@example.com", "János");

        verify(session).invalidate();

        assertEquals("redirect:/login", result);
    }

    @Test
    void updatePassword_WithMismatchedPasswords_ShouldReturnError() {
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn("old_user");
        when(userService.getUserByUsername("old_user")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("oldPw123", "encoded_pw")).thenReturn(true);

        String result = userController.updatePassword("oldPw123", "newPw1234", "masikJelszo", auth, redirectAttributes, request);

        verify(redirectAttributes).addFlashAttribute("errorPassword", "Az új jelszavak nem egyeznek!");
        assertEquals("redirect:/profile", result);

        verify(userService, never()).updateUser(any());
    }
}