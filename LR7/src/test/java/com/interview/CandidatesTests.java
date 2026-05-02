package com.interview;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.interview.entity.User;
import com.interview.entity.User.Role;
import com.interview.repository.UserRepository;

class CandidatesTests extends IntegrationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final SimpleGrantedAuthority candidateAuthority = new SimpleGrantedAuthority("ROLE_CANDIDATE");
    private final SimpleGrantedAuthority interviewerAuthority = new SimpleGrantedAuthority("ROLE_INTERVIEWER");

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
                .role(Role.ROLE_CANDIDATE)
                .build())
                .getId();

        mockMvc.perform(get("/candidates/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", name)).authorities(interviewerAuthority)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.username").value(name));
    }

    @Test
    void testGetAll() throws Exception {
        userRepository.save(User.builder()
                .username("first")
                .password(passwordEncoder.encode("pass"))
                .role(Role.ROLE_CANDIDATE)
                .build())
                .getId();

        userRepository.save(User.builder()
                .username("second")
                .password(passwordEncoder.encode("pass"))
                .role(Role.ROLE_CANDIDATE)
                .build())
                .getId();

        mockMvc.perform(get("/candidates")
                .with(jwt().authorities(interviewerAuthority)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testUpdate() throws Exception {
        var id = userRepository.save(User.builder()
                .username("name")
                .password(passwordEncoder.encode("pass"))
                .role(Role.ROLE_CANDIDATE)
                .build())
                .getId();

        var content = """
                {
                    "username": "new",
                    "password": "pass"
                }
                """;

        mockMvc.perform(put("/candidates/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", "name")).authorities(candidateAuthority))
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
                .role(Role.ROLE_CANDIDATE)
                .build())
                .getId();

        mockMvc.perform(delete("/candidates/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", "name")).authorities(candidateAuthority)))
                .andExpect(status().isNoContent());
    }
}