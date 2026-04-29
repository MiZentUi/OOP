package com.interview.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.interview.entity.User;
import com.interview.entity.User.Role;
import com.interview.exception.LoginException;
import com.interview.model.LoginRequest;
import com.interview.model.UserRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final JwtService jwtService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public String signUpInterviewer(UserRequest userRequest) {
        return signUp(userRequest, Role.ROLE_INTERVIEWER);
    }

    public String signUpCandidate(UserRequest userRequest) {
        return signUp(userRequest, Role.ROLE_CANDIDATE);
    }

    private String signUp(UserRequest userRequst, User.Role role) {
        var user = User.builder()
                .username(userRequst.getUsername())
                .password(passwordEncoder.encode(userRequst.getPassword()))
                .role(role)
                .build();
        userService.create(user);
        return jwtService.generateToken(user);
    }

    public String login(LoginRequest loginRequest) {
        var username = loginRequest.getUsername();
        if (username == null) {
            throw new LoginException("Username is null!");
        }

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                username,
                loginRequest.getPassword()));

        var user = userService.userDetailsService().loadUserByUsername(username);
        return jwtService.generateToken(user);
    }
}
