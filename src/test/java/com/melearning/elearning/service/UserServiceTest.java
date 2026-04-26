package com.melearning.elearning.service;

import com.melearning.elearning.model.User;
import com.melearning.elearning.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("tesztuser");
        testUser.setEmail("teszt@example.com");
        testUser.setPassword("titkositott_jelszo_hash");
    }

    @Test
    void saveUser_ShouldEncodePassword() {
        when(passwordEncoder.encode(anyString())).thenReturn("uj_hash");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.saveUser(testUser);

        verify(passwordEncoder, times(1)).encode(anyString());
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    void updateUser_ShouldNotEncodePassword() {
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.updateUser(testUser);

        verify(userRepository, times(1)).save(testUser);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void existsByUsername_ShouldReturnTrueIfExists() {
        when(userRepository.existsByUsername("tesztuser")).thenReturn(true);
        assertTrue(userService.existsByUsername("tesztuser"));
    }
}