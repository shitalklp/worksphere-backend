package com.worksphere.service;

import com.worksphere.dto.AuthResponseDTO;
import com.worksphere.dto.LoginRequestDTO;
import com.worksphere.dto.RegisterRequestDTO;
import com.worksphere.dto.UserResponseDTO;
import com.worksphere.entity.User;
import com.worksphere.exception.DuplicateEmailException;
import com.worksphere.repository.UserRepository;
import com.worksphere.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public UserResponseDTO registerUser(
            RegisterRequestDTO registerRequestDTO) {

        if (userRepository.existsByEmail(registerRequestDTO.getEmail())) {
            throw new DuplicateEmailException("Email already exists");
        }

        User user = new User();

        user.setName(registerRequestDTO.getName());
        user.setEmail(registerRequestDTO.getEmail());

        user.setPassword(
                passwordEncoder.encode(registerRequestDTO.getPassword())
        );

        User savedUser = userRepository.save(user);

        return new UserResponseDTO(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail()
        );


    }
    public AuthResponseDTO loginUser(LoginRequestDTO loginRequestDTO) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDTO.getEmail(),
                        loginRequestDTO.getPassword()
                )
        );

        User user = userRepository.findByEmail(loginRequestDTO.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        String token = jwtService.generateToken(user.getEmail());

        return new AuthResponseDTO(
                token,
                "Bearer",
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }


}