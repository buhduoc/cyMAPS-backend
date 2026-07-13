package com.cymap.ms_usuarios.controller;

import com.cymap.ms_usuarios.DTO.LoginJWTDTO;
import com.cymap.ms_usuarios.DTO.ResponseDTO;
import com.cymap.ms_usuarios.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ResponseDTO> login(@Valid @RequestBody LoginJWTDTO login) {
        return ResponseEntity.ok(authService.login(login));
    }
}
