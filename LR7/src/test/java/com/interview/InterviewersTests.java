package com.interview;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.interview.entity.User;
import com.interview.entity.User.Role;
import com.interview.repository.UserRepository;

class InterviewersTests extends IntegrationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_INTERVIEWER");

    @AfterEach
    void clean() {
        userRepository.deleteAll();
    }

    @Test
    void testGetById() throws Exception {
        var name = "walter";

        var id = userRepository.save(User.builder()
                .username(name)
                .password(passwordEncoder.encode("pass"))
                .role(Role.ROLE_INTERVIEWER)
                .build())
                .getId();

        mockMvc.perform(get("/interviewers/{id}", id)
                .with(jwt().authorities(authority)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.username").value(name));
    }

    @Test
    void testGetAll() throws Exception {
        userRepository.save(User.builder()
                .username("first")
                .password(passwordEncoder.encode("pass"))
                .role(Role.ROLE_INTERVIEWER)
                .build())
                .getId();

        userRepository.save(User.builder()
                .username("second")
                .password(passwordEncoder.encode("pass"))
                .role(Role.ROLE_INTERVIEWER)
                .build())
                .getId();

        mockMvc.perform(get("/interviewers")
                .with(jwt().authorities(authority)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testUpdate() throws Exception {
        var id = userRepository.save(User.builder()
                .username("name")
                .password(passwordEncoder.encode("pass"))
                .role(Role.ROLE_INTERVIEWER)
                .build())
                .getId();

        var content = """
                {
                    "username": "new",
                    "password": "pass"
                }
                """;

        mockMvc.perform(put("/interviewers/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", "name")).authorities(authority))
                .contentType(MediaType.APPLICATION_JSON)
                .content(content))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.username").value("new"));
    }

    @Test
    void testDelete() throws Exception {
        var id = userRepository.save(User.builder()
                .username("name")
                .password(passwordEncoder.encode("pass"))
                .role(Role.ROLE_INTERVIEWER)
                .build())
                .getId();

        mockMvc.perform(delete("/interviewers/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", "name")).authorities(authority)))
                .andExpect(status().isNoContent());

        assertFalse(userRepository.existsById(id));
    }
}