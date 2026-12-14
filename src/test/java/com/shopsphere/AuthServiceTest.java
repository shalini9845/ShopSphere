
package com.shopsphere;

import com.shopsphere.service.AuthService;
import com.shopsphere.dto.RegisterRequest;
import com.shopsphere.entity.User;
import com.shopsphere.repository.UserRepository;
import com.shopsphere.security.JwtService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import com.shopsphere.dto.LoginRequest;
import java.util.Optional;
import com.shopsphere.dto.ChangePasswordRequest;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void testRegister() {

        RegisterRequest request = new RegisterRequest();

        request.setName("Test User");
        request.setEmail("test@example.com");
        request.setPassword("Test@123");

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Test@123"))
                .thenReturn("encodedPassword");

        String result = authService.register(request);

        assertEquals("User registered successfully", result);

        verify(userRepository, times(1))
                .existsByEmail("test@example.com");

        verify(passwordEncoder, times(1))
                .encode("Test@123");

        verify(userRepository, times(1))
                .save(any(User.class));
    }

    @Test
    void testRegisterDuplicateEmail() {

        RegisterRequest request = new RegisterRequest();

        request.setName("Test User");
        request.setEmail("test@example.com");
        request.setPassword("Test@123");

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(request));

        assertEquals(409, exception.getStatusCode().value());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLogin() {

        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("Test@123");

        User user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setRole("USER");
        user.setActive(true);
        user.setTokenVersion(0L);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("Test@123", "encodedPassword"))
                .thenReturn(true);

        when(jwtService.generateToken("test@example.com", "USER", 0L))
                .thenReturn("mock-jwt-token");

        String result = authService.login(request);

        assertEquals("mock-jwt-token", result);

        verify(userRepository, times(1))
                .findByEmail("test@example.com");

        verify(passwordEncoder, times(1))
                .matches("Test@123", "encodedPassword");

        verify(jwtService, times(1))
                .generateToken("test@example.com", "USER", 0L);
    }

    @Test
    void testLoginUserNotFound() {

        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@example.com");
        request.setPassword("Test@123");

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(request));

        assertEquals(401, exception.getStatusCode().value());

        verify(passwordEncoder, never())
                .matches(anyString(), anyString());

        verify(jwtService, never())
                .generateToken(anyString(), anyString(), anyLong());
    }

    @Test
    void testLoginDeactivatedUser() {

        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("Test@123");

        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setActive(false);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(request));

        assertEquals(403, exception.getStatusCode().value());

        verify(passwordEncoder, never())
                .matches(anyString(), anyString());

        verify(jwtService, never())
                .generateToken(anyString(), anyString(), anyLong());
    }

    @Test
    void testLoginWrongPassword() {

        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("Wrong@123");

        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setActive(true);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("Wrong@123", "encodedPassword"))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(request));

        assertEquals(401, exception.getStatusCode().value());

        verify(jwtService, never())
                .generateToken(anyString(), anyString(), anyLong());
    }

    @Test
    void testChangePassword() {

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("Old@123");
        request.setNewPassword("New@123");

        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("encodedOldPassword");
        user.setTokenVersion(0L);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("Old@123", "encodedOldPassword"))
                .thenReturn(true);

        when(passwordEncoder.matches("New@123", "encodedOldPassword"))
                .thenReturn(false);

        when(passwordEncoder.encode("New@123"))
                .thenReturn("encodedNewPassword");

        String result = authService.changePassword("test@example.com", request);

        assertEquals("Password changed successfully", result);
        assertEquals("encodedNewPassword", user.getPassword());
        assertEquals(1L, user.getTokenVersion());

        verify(userRepository, times(1)).save(user);
    }

    @Test
    void testChangePasswordWrongCurrentPassword() {

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("Wrong@123");
        request.setNewPassword("New@123");

        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("encodedOldPassword");
        user.setTokenVersion(0L);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("Wrong@123", "encodedOldPassword"))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.changePassword("test@example.com", request));

        assertEquals(400, exception.getStatusCode().value());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testChangePasswordSameAsCurrentPassword() {

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("Old@123");
        request.setNewPassword("Old@123");

        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("encodedOldPassword");
        user.setTokenVersion(0L);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("Old@123", "encodedOldPassword"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.changePassword("test@example.com", request));

        assertEquals(400, exception.getStatusCode().value());

        verify(userRepository, never()).save(any(User.class));
    }
}
