package com.campuslostfoundplatform.controller;

import com.campuslostfoundplatform.dto.UserDto;
import com.campuslostfoundplatform.dto.UserRegistrationDto;
import com.campuslostfoundplatform.dto.UserUpdateDto;
import com.campuslostfoundplatform.entity.User;
import com.campuslostfoundplatform.security.CustomUserDetails;
import com.campuslostfoundplatform.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * User registration endpoint.
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegistrationDto registrationDto) {
        logger.info("Received registration request for username: {}", registrationDto.getUsername());
        logger.debug("Full registration DTO received: {}", registrationDto.toString());

        User user = new User();
        user.setUsername(registrationDto.getUsername());
        user.setPassword(registrationDto.getPassword());
        user.setEmail(registrationDto.getEmail());

        Optional<User> registeredUser = userService.registerUser(user);

        if (registeredUser.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "User registered successfully!");
            logger.info("User '{}' registered successfully.", registrationDto.getUsername());
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } else {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Username or Email already exists.");
            logger.warn("Registration failed for username '{}': user already exists.", registrationDto.getUsername());
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Endpoint to get current logged-in user's information.
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDto> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        logger.info("Fetching current user info for: {}", username);

        return userService.findByUsername(username)
                .map(user -> {
                    Collection<String> roles = Arrays.stream(user.getRole().split(","))
                            .collect(Collectors.toList());
                    UserDto userDto = new UserDto(user.getId(), user.getUsername(), user.getEmail(), roles);
                    return ResponseEntity.ok(userDto);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Endpoint to update current logged-in user's information.
     */
    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> updateCurrentUser(@Valid @RequestBody UserUpdateDto userUpdateDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication.getPrincipal() instanceof CustomUserDetails)) {
            return new ResponseEntity<>("Error: User details not found in security context.", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getId();

        logger.info("Received update request for user ID: {}", userId);
        logger.debug("Update DTO received: {}", userUpdateDto.toString());

        try {
            User updatedUser = userService.updateUser(userId, userUpdateDto);

            Collection<String> roles = Arrays.stream(updatedUser.getRole().split(","))
                    .collect(Collectors.toList());
            UserDto userDto = new UserDto(updatedUser.getId(), updatedUser.getUsername(), updatedUser.getEmail(), roles);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "User updated successfully!");
            response.put("user", userDto);

            logger.info("User with ID '{}' updated successfully.", userId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            logger.warn("Update failed for user ID '{}': {}", userId, e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }
    }
}
