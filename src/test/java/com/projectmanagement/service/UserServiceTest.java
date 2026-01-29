package com.projectmanagement.service;

import com.projectmanagement.entity.User;
import com.projectmanagement.repository.TeamRepository;
import com.projectmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private com.projectmanagement.mapper.EntityMapper entityMapper;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_success() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("plain");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("plain")).thenReturn("encoded");

        User saved = new User();
        saved.setId(UUID.randomUUID());
        saved.setEmail(user.getEmail());
        saved.setPassword("encoded");

        when(userRepository.save(any(User.class))).thenReturn(saved);

        User result = userService.createUser(user);

        assertNotNull(result);
        assertEquals("encoded", result.getPassword());
        verify(passwordEncoder).encode("plain");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_duplicateEmail_throws() {
        User user = new User();
        user.setEmail("dup@example.com");
        user.setPassword("pw");

        when(userRepository.findByEmail("dup@example.com")).thenReturn(Optional.of(new User()));

        assertThrows(com.projectmanagement.exception.DuplicateResourceException.class, () -> userService.createUser(user));
        verify(userRepository, never()).save(any());
    }
}
