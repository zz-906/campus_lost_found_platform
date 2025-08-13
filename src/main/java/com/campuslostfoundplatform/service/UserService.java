package com.campuslostfoundplatform.service;

import com.campuslostfoundplatform.dto.UserUpdateDto;
import com.campuslostfoundplatform.entity.User;
import com.campuslostfoundplatform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Optional<User> registerUser(User user) {
        if (userRepository.existsByUsername(user.getUsername()) || userRepository.existsByEmail(user.getEmail())) {
            return Optional.empty();
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("ROLE_USER");
        }
        User savedUser = userRepository.save(user);

        return Optional.of(savedUser);
    }

    public Optional<User> findUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Gets the currently authenticated user entity.
     * @return The current user entity, or throws an exception if not authenticated.
     */
    public User getCurrentAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof UserDetails)) {
            throw new IllegalStateException("User not authenticated or authentication principal is not UserDetails");
        }
        String username = ((UserDetails) authentication.getPrincipal()).getUsername();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database: " + username));
    }

    /**
     * Updates a user's profile information.
     * @param userId The ID of the user to update.
     * @param userUpdateDto DTO containing the new information.
     * @return The updated user entity.
     * @throws RuntimeException if the new username or email is already taken.
     */
    @Transactional
    public User updateUser(Long userId, UserUpdateDto userUpdateDto) {
        User userToUpdate = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        // Update username if provided and different
        if (StringUtils.hasText(userUpdateDto.getUsername()) && !userUpdateDto.getUsername().equals(userToUpdate.getUsername())) {
            if (userRepository.existsByUsername(userUpdateDto.getUsername())) {
                throw new RuntimeException("Error: Username is already taken!");
            }
            userToUpdate.setUsername(userUpdateDto.getUsername());
        }

        // Update email if provided and different
        if (StringUtils.hasText(userUpdateDto.getEmail()) && !userUpdateDto.getEmail().equals(userToUpdate.getEmail())) {
            if (userRepository.existsByEmail(userUpdateDto.getEmail())) {
                throw new RuntimeException("Error: Email is already in use!");
            }
            userToUpdate.setEmail(userUpdateDto.getEmail());
        }

        // Update password if provided
        if (StringUtils.hasText(userUpdateDto.getPassword())) {
            userToUpdate.setPassword(passwordEncoder.encode(userUpdateDto.getPassword()));
        }

        return userRepository.save(userToUpdate);
    }
}
