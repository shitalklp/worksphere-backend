package com.worksphere.service;

import com.worksphere.dto.UserRequestDTO;
import com.worksphere.dto.UserResponseDTO;
import com.worksphere.entity.User;
import com.worksphere.exception.DuplicateEmailException;
import com.worksphere.exception.ResourceNotFoundException;
import com.worksphere.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor Injection
    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Create User
    public UserResponseDTO saveUser(UserRequestDTO userRequestDTO) {

        if (userRepository.existsByEmail(userRequestDTO.getEmail())) {
            throw new DuplicateEmailException("Email already exists");
        }

        User user = new User();

        user.setName(userRequestDTO.getName());
        user.setEmail(userRequestDTO.getEmail());
        user.setPassword(
                passwordEncoder.encode(userRequestDTO.getPassword())
        );

        User savedUser = userRepository.save(user);

        return convertToResponseDTO(savedUser);
    }

    // Get All Users
    public List<UserResponseDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::convertToResponseDTO)
                .toList();
    }

    // Get User By ID
    public UserResponseDTO getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );

        return convertToResponseDTO(user);
    }

    // Update User
    public UserResponseDTO updateUser(
            Long id,
            UserRequestDTO updatedUserDTO) {

        User existingUser = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );

        if (userRepository.existsByEmailAndIdNot(
                updatedUserDTO.getEmail(), id)) {

            throw new DuplicateEmailException("Email already exists");
        }

        existingUser.setName(updatedUserDTO.getName());
        existingUser.setEmail(updatedUserDTO.getEmail());

        existingUser.setPassword(
                passwordEncoder.encode(updatedUserDTO.getPassword())
        );

        User savedUser = userRepository.save(existingUser);

        return convertToResponseDTO(savedUser);
    }

    // Delete User
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );

        userRepository.delete(user);
    }

    // Convert Entity to Response DTO
    private UserResponseDTO convertToResponseDTO(User user) {

        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}