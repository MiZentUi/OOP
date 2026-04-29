package com.interview.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import com.interview.api.AuthenticationApi;
import com.interview.model.LoginRequest;
import com.interview.model.UserRequest;
import com.interview.service.AuthService;

@Controller
@RequiredArgsConstructor
public class AuthController implements AuthenticationApi {
    private final AuthService service;

    @Override
    public ResponseEntity<String> createInterviewer(@Valid UserRequest userRequest) {
        return ResponseEntity.ok(service.signUpInterviewer(userRequest));
    }

    @Override
    public ResponseEntity<String> createCandidate(@Valid UserRequest userRequest) {
        return ResponseEntity.ok(service.signUpCandidate(userRequest));
    }

    @Override
    public ResponseEntity<String> login(
            @Parameter(name = "LoginRequest", description = "", required = true) @Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(service.login(loginRequest));
    }
}
