
package com.worksphere.controller;

import com.worksphere.dto.RegisterRequestDTO;
import com.worksphere.dto.UserResponseDTO;
import com.worksphere.dto.LoginRequestDTO;
import com.worksphere.dto.AuthResponseDTO;
import com.worksphere.service.AuthService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public UserResponseDTO registerUser(
            @Valid @RequestBody RegisterRequestDTO registerRequestDTO) {

        return authService.registerUser(registerRequestDTO);
    }

    @PostMapping("/login")
    public AuthResponseDTO loginUser(
            @Valid @RequestBody LoginRequestDTO loginRequestDTO) {

        return authService.loginUser(loginRequestDTO);
    }
}
