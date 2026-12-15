package com.expensetracker.expense_tracker.service;

import com.expensetracker.expense_tracker.dto.RegisterRequest;
import com.expensetracker.expense_tracker.dto.UserResponse;
import com.expensetracker.expense_tracker.entity.User;
import com.expensetracker.expense_tracker.exception.DuplicateResourceException;
import com.expensetracker.expense_tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void register_savesHashedPassword_andCleansInput() {
        RegisterRequest request = new RegisterRequest(" Asha ", "Asha@Gmail.com", "Secret123");

        when(userRepository.existsByEmail("asha@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("Secret123")).thenReturn("HASHED");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            user.setCreatedAt(LocalDateTime.now());
            return user;
        });

        UserResponse response = userService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User savedUser = captor.getValue();

        assertEquals("HASHED", savedUser.getPassword());
        assertEquals("asha@gmail.com", savedUser.getEmail());
        assertEquals("Asha", savedUser.getName());
        assertEquals(1L, response.id());
        assertEquals("asha@gmail.com", response.email());
    }

    @Test
    void register_duplicateEmail_throwsAndSavesNothing() {
        RegisterRequest request = new RegisterRequest("Asha", "asha@gmail.com", "Secret123");
        when(userRepository.existsByEmail("asha@gmail.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.register(request));

        verify(userRepository, never()).save(any(User.class));
    }
}