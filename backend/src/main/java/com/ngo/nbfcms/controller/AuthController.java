package com.ngo.nbfcms.controller;

import com.ngo.nbfcms.dto.AuthResponse;
import com.ngo.nbfcms.dto.LoginRequest;
import com.ngo.nbfcms.dto.UserDTO;
import com.ngo.nbfcms.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /** Returns the currently authenticated user's profile. */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDTO> me() {
        return ResponseEntity.ok(UserDTO.from(authService.getCurrentUser()));
    }
}
