package com.melearning.elearning.service;

import com.melearning.elearning.model.Role;
import com.melearning.elearning.model.User;
import com.melearning.elearning.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("teszt_diak");
        testUser.setPassword("titkosJelszo");
        testUser.setRole(Role.STUDENT);
    }

    @Test
    void loadUserByUsername_WhenUserExists_ShouldReturnUserDetails() {
        when(userRepository.findByUsername("teszt_diak")).thenReturn(Optional.of(testUser));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("teszt_diak");

        assertNotNull(userDetails);
        assertEquals("teszt_diak", userDetails.getUsername());
        assertEquals("titkosJelszo", userDetails.getPassword());

        boolean hasStudentRole = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));
        assertTrue(hasStudentRole, "A felhasználónak rendelkeznie kell a ROLE_STUDENT jogosultsággal!");
    }

    @Test
    void loadUserByUsername_WhenUserDoesNotExist_ShouldThrowException() {
        when(userRepository.findByUsername("nemletezo")).thenReturn(Optional.empty());

        Exception exception = assertThrows(UsernameNotFoundException.class, () -> {
            customUserDetailsService.loadUserByUsername("nemletezo");
        });

        assertTrue(exception.getMessage().contains("Felhasználó nem található"));
    }
}