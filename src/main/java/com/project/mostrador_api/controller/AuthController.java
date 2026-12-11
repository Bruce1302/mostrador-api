package com.project.mostrador_api.controller;

import com.project.mostrador_api.dto.authDTO.AuthRequestDTO;
import com.project.mostrador_api.dto.authDTO.AuthResponseDTO;
import com.project.mostrador_api.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService)
    {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO requestDTO)
    {
        return ResponseEntity.ok(authService.login(requestDTO));
    }
}
