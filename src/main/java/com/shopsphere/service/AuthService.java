package com.shopsphere.service;

import com.shopsphere.dto.RegisterRequest;
import com.shopsphere.dto.ChangePasswordRequest;
import com.shopsphere.dto.LoginRequest;
import com.shopsphere.entity.User;
import com.shopsphere.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.shopsphere.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

        private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(AuthService.class);
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtService jwtService;

        public AuthService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        JwtService jwtService) {

                this.userRepository = userRepository;
                this.passwordEncoder = passwordEncoder;
                this.jwtService = jwtService;
        }

        public String register(RegisterRequest request) {

                logger.info("Registering new user with email: {}", request.getEmail());

                if (userRepository.existsByEmail(request.getEmail())) {
                        logger.warn("Registration failed: Email already exists");

                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Email already registered");
                }

                User user = new User();

                user.setName(request.getName());
                user.setEmail(request.getEmail());
                user.setPassword(passwordEncoder.encode(request.getPassword()));
                user.setRole("USER");

                userRepository.save(user);

                logger.info("User registered successfully");

                return "User registered successfully";
        }

        public String login(LoginRequest request) {

                logger.info("Login attempt for email: {}", request.getEmail());

                User user = userRepository.findByEmail(request.getEmail())
                                .orElseThrow(() -> {
                                        logger.warn("Login failed: User not found");
                                        return new ResponseStatusException(
                                                        HttpStatus.UNAUTHORIZED,
                                                        "Invalid email or password");
                                });

                if (!user.isActive()) {
                        logger.warn("Login failed: Account is deactivated");

                        throw new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        "Account is deactivated");
                }

                if (!passwordEncoder.matches(
                                request.getPassword(), user.getPassword())) {

                        logger.warn("Login failed: Invalid credentials");

                        throw new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Invalid email or password");
                }

                String token = jwtService.generateToken(
                                user.getEmail(),
                                user.getRole(),
                                user.getTokenVersion());

                logger.info("Login successful for email: {}", user.getEmail());

                return token;
        }

        public String changePassword(
                        String email,
                        ChangePasswordRequest request) {

                logger.info("Password change requested for user: {}", email);
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "User not found"));

                if (!passwordEncoder.matches(
                                request.getCurrentPassword(),
                                user.getPassword())) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "Current password is incorrect");
                }

                if (passwordEncoder.matches(
                                request.getNewPassword(),
                                user.getPassword())) {

                        throw new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "New password must be different from current password");
                }

                user.setPassword(passwordEncoder.encode(request.getNewPassword()));
                user.setTokenVersion(user.getTokenVersion() + 1);

                userRepository.save(user);
                logger.info("Password changed successfully for user: {}", email);

                return "Password changed successfully";
        }
}
