package com.interview;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import com.interview.entity.Slot;
import com.interview.entity.User;
import com.interview.entity.User.Role;
import com.interview.repository.SlotRepository;
import com.interview.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;

class SlotsTests extends IntegrationTests {

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private UserRepository userRepository;

    private final SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_INTERVIEWER");

    private final User user = User.builder()
            .username("user")
            .password("pass")
            .role(Role.ROLE_INTERVIEWER)
            .build();

    @BeforeEach
    void auth() {
        userRepository.save(user);
    }

    @AfterEach
    void clean() {
        slotRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void testCreate() throws Exception {
        var content = """
                {
                    "begin": "2026-04-17T12:00:00Z",
                    "end": "2026-04-17T13:00:00Z"
                }
                """;

        var result = mockMvc.perform(
                post("/slots")
                        .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername()))
                                .authorities(authority))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.begin").value("2026-04-17T12:00:00Z"))
                .andExpect(jsonPath("$.end").value("2026-04-17T13:00:00Z"))
                .andReturn();

        int id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        assertTrue(slotRepository.existsById((long) id));
    }

    @Test
    void testGetAll() throws Exception {
        slotRepository.save(Slot.builder()
                .interviewer(user)
                .begin(OffsetDateTime.parse("2026-04-17T12:00:00Z"))
                .end(OffsetDateTime.parse("2026-04-17T13:00:00Z"))
                .build())
                .getId();

        slotRepository.save(Slot.builder()
                .interviewer(user)
                .begin(OffsetDateTime.parse("2026-04-17T13:00:00Z"))
                .end(OffsetDateTime.parse("2026-04-17T14:00:00Z"))
                .build())
                .getId();

        mockMvc.perform(get("/slots")
                .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testUpdate() throws Exception {
        var id = slotRepository.save(Slot.builder()
                .interviewer(user)
                .begin(OffsetDateTime.parse("2026-04-17T12:00:00Z"))
                .end(OffsetDateTime.parse("2026-04-17T13:00:00Z"))
                .build())
                .getId();

        var content = """
                {
                    "begin": "2026-04-17T12:00:00Z",
                    "end": "2026-04-17T14:00:00Z"
                }
                """;

        mockMvc.perform(put("/slots/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority))
                .contentType(MediaType.APPLICATION_JSON)
                .content(content))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.begin").value("2026-04-17T12:00:00Z"))
                .andExpect(jsonPath("$.end").value("2026-04-17T14:00:00Z"));
    }

    @Test
    void testDelete() throws Exception {
        var id = slotRepository.save(Slot.builder()
                .interviewer(user)
                .begin(OffsetDateTime.parse("2026-04-17T12:00:00Z"))
                .end(OffsetDateTime.parse("2026-04-17T13:00:00Z"))
                .build())
                .getId();

        mockMvc.perform(delete("/slots/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority)))
                .andExpect(status().isNoContent());

        assertFalse(slotRepository.existsById(id));
    }
}
