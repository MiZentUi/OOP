package com.interview;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.interview.entity.User;
import com.interview.entity.User.Role;
import com.interview.repository.UserRepository;

class AuthenticationTests extends IntegrationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @AfterEach
    void cleanDatabase() {
        userRepository.deleteAll();
    }

    @Test
    void testInterviewerSignIn() throws Exception {
        var content = """
                {
                    "username": "walter",
                    "password": "12345Walter"
                }
                """;

        mockMvc.perform(
                post("/interviewers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isOk());

        assertTrue(userRepository.existsByUsername("walter"));
    }

    @Test
    void testCandidateSignIn() throws Exception {
        var content = """
                {
                    "username": "walter",
                    "password": "12345Walter"
                }
                """;

        mockMvc.perform(
                post("/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isOk());

        assertTrue(userRepository.existsByUsername("walter"));
    }

    @Test
    void testLogIn() throws Exception {
        userRepository.save(User.builder()
                .username("walter")
                .password(passwordEncoder.encode("12345Walter"))
                .role(Role.ROLE_INTERVIEWER)
                .build());

        var content = """
                {
                    "username": "walter",
                    "password": "12345Walter"
                }
                """;

        mockMvc.perform(
                post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isOk());
    }
}
