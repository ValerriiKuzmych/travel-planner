package io.github.valeriikuzmych.travelplanner.service.user;

import io.github.valeriikuzmych.travelplanner.entity.User;
import io.github.valeriikuzmych.travelplanner.exception.UserRegistrationException;
import io.github.valeriikuzmych.travelplanner.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserServiceImpl userService;

    @Test
    void registerUser_normalizesEmailBeforeSaving() {

        when(userRepository.existsByEmail("anna@mail.com")).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn("hashed");

        userService.registerUser("  Anna@Mail.COM ", "secret");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("anna@mail.com", captor.getValue().getEmail());
    }

    @Test
    void registerUser_existingEmailInOtherCase_throws() {

        when(userRepository.existsByEmail("anna@mail.com")).thenReturn(true);

        assertThrows(UserRegistrationException.class,
                () -> userService.registerUser("ANNA@mail.com", "secret"));

        verify(userRepository, never()).save(any());
    }
}