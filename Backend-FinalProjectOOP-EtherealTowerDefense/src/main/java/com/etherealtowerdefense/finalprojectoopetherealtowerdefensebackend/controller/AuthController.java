package com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.controller;

import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.dto.Dto;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.AuthToken;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.model.GameUser;
import com.etherealtowerdefense.finalprojectoopetherealtowerdefensebackend.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Dto.RegisterRequest request) {
        GameUser user = auth.register(request.username(), request.password());
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("id", user.getId(), "username", user.getUsername()));
    }

    @PostMapping("/login")
    public Dto.LoginResponse login(@RequestBody Dto.LoginRequest request) {
        AuthToken token = auth.login(request.username(), request.password());
        return new Dto.LoginResponse(token.getToken(), token.getExpiresAt());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        auth.logout(authorization);
        return ResponseEntity.noContent().build();
    }
}
