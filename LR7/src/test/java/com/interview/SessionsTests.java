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
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import com.interview.entity.Session;
import com.interview.entity.Slot;
import com.interview.entity.Subject;
import com.interview.entity.Task;
import com.interview.entity.Task.Difficulty;
import com.interview.entity.User;
import com.interview.entity.User.Role;
import com.interview.repository.SessionRepository;
import com.interview.repository.SlotRepository;
import com.interview.repository.SubjectRepository;
import com.interview.repository.TaskRepository;
import com.interview.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;

class SessionsTests extends IntegrationTests {

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private SubjectRepository subjectRepository;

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
        sessionRepository.deleteAll();
        userRepository.deleteAll();
        slotRepository.deleteAll();
        taskRepository.deleteAll();
        subjectRepository.deleteAll();
    }

    @Test
    void testCreate() throws Exception {
        var candidate = userRepository.save(User.builder()
                .username("candidate")
                .password("pass")
                .role(Role.ROLE_CANDIDATE)
                .build());

        var slot = slotRepository.save(Slot.builder()
                .begin(OffsetDateTime.parse("2026-04-17T12:00:00Z"))
                .end(OffsetDateTime.parse("2026-04-17T13:00:00Z"))
                .interviewer(user)
                .build());

        var subject = subjectRepository.save(Subject.builder().name("subject").build());

        var tasks = Set.of(
                taskRepository.save(Task.builder()
                        .difficulty(Difficulty.JUNIOR)
                        .subject(subject)
                        .statement("statement1")
                        .build()),
                taskRepository.save(Task.builder()
                        .difficulty(Difficulty.MIDDLE)
                        .subject(subject)
                        .statement("statement2")
                        .build()));

        var content = new StringBuilder();

        content.append("{");
        content.append("\"candidate\": ").append(candidate.getId()).append(",");
        content.append("\"slot\": ").append(slot.getId()).append(",");
        content.append("\"tasks\": ").append(
                tasks.stream().map(Task::getId).map(String::valueOf)
                        .collect(Collectors.joining(", ", "[", "]")));
        content.append("}");

        var result = mockMvc.perform(
                post("/sessions")
                        .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername()))
                                .authorities(authority))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content.toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.candidate.id").value(candidate.getId()))
                .andExpect(jsonPath("$.slot.id").value(slot.getId()))
                .andExpect(jsonPath("$.tasks.length()").value(tasks.size()))
                .andReturn();

        int id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        assertTrue(sessionRepository.existsById((long) id));
    }

    @Test
    void testGetById() throws Exception {
        var candidate = userRepository.save(User.builder()
                .username("candidate")
                .password("pass")
                .role(Role.ROLE_CANDIDATE)
                .build());

        var slot = slotRepository.save(Slot.builder()
                .begin(OffsetDateTime.parse("2026-04-17T12:00:00Z"))
                .end(OffsetDateTime.parse("2026-04-17T13:00:00Z"))
                .interviewer(user)
                .build());

        var subject = subjectRepository.save(Subject.builder().name("subject").build());

        var tasks = Set.of(
                taskRepository.save(Task.builder()
                        .difficulty(Difficulty.JUNIOR)
                        .subject(subject)
                        .statement("statement1")
                        .build()),
                taskRepository.save(Task.builder()
                        .difficulty(Difficulty.MIDDLE)
                        .subject(subject)
                        .statement("statement2")
                        .build()));

        var id = sessionRepository.save(Session.builder()
                .candidate(candidate)
                .slot(slot)
                .tasks(tasks)
                .build())
                .getId();

        mockMvc.perform(get("/sessions/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.candidate.id").value(candidate.getId()))
                .andExpect(jsonPath("$.slot.id").value(slot.getId()))
                .andExpect(jsonPath("$.tasks.length()").value(tasks.size()));
    }

    @Test
    void testGetAll() throws Exception {
        var candidate = userRepository.save(User.builder()
                .username("candidate")
                .password("pass")
                .role(Role.ROLE_CANDIDATE)
                .build());

        var slot = slotRepository.save(Slot.builder()
                .begin(OffsetDateTime.parse("2026-04-17T12:00:00Z"))
                .end(OffsetDateTime.parse("2026-04-17T13:00:00Z"))
                .interviewer(user)
                .build());

        var subject = subjectRepository.save(Subject.builder().name("subject").build());

        var tasks = Set.of(
                taskRepository.save(Task.builder()
                        .difficulty(Difficulty.JUNIOR)
                        .subject(subject)
                        .statement("statement1")
                        .build()),
                taskRepository.save(Task.builder()
                        .difficulty(Difficulty.MIDDLE)
                        .subject(subject)
                        .statement("statement2")
                        .build()));

        sessionRepository.save(Session.builder()
                .candidate(candidate)
                .slot(slot)
                .tasks(tasks)
                .build())
                .getId();

        sessionRepository.save(Session.builder()
                .candidate(candidate)
                .slot(slot)
                .tasks(tasks)
                .build())
                .getId();

        mockMvc.perform(get("/sessions")
                .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testUpdate() throws Exception {
        var candidate = userRepository.save(User.builder()
                .username("candidate")
                .password("pass")
                .role(Role.ROLE_CANDIDATE)
                .build());

        var newCandidate = userRepository.save(User.builder()
                .username("new_candidate")
                .password("pass")
                .role(Role.ROLE_CANDIDATE)
                .build());

        var slot = slotRepository.save(Slot.builder()
                .begin(OffsetDateTime.parse("2026-04-17T12:00:00Z"))
                .end(OffsetDateTime.parse("2026-04-17T13:00:00Z"))
                .interviewer(user)
                .build());

        var newSlot = slotRepository.save(Slot.builder()
                .begin(OffsetDateTime.parse("2026-04-17T13:00:00Z"))
                .end(OffsetDateTime.parse("2026-04-17T14:00:00Z"))
                .interviewer(user)
                .build());

        var subject = subjectRepository.save(Subject.builder().name("subject").build());

        var tasks = Set.of(
                taskRepository.save(Task.builder()
                        .difficulty(Difficulty.JUNIOR)
                        .subject(subject)
                        .statement("statement1")
                        .build()),
                taskRepository.save(Task.builder()
                        .difficulty(Difficulty.MIDDLE)
                        .subject(subject)
                        .statement("statement2")
                        .build()));

        var id = sessionRepository.save(Session.builder()
                .candidate(candidate)
                .slot(slot)
                .tasks(tasks)
                .build())
                .getId();

        var content = new StringBuilder();

        content.append("{");
        content.append("\"candidate\": ").append(newCandidate.getId()).append(",");
        content.append("\"slot\": ").append(newSlot.getId()).append(",");
        content.append("\"tasks\": ").append(
                tasks.stream().map(Task::getId).map(String::valueOf)
                        .collect(Collectors.joining(", ", "[", "]")));
        content.append("}");

        mockMvc.perform(put("/sessions/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority))
                .contentType(MediaType.APPLICATION_JSON)
                .content(content.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.candidate.id").value(newCandidate.getId()))
                .andExpect(jsonPath("$.slot.id").value(newSlot.getId()))
                .andExpect(jsonPath("$.tasks.length()").value(tasks.size()));
    }

    @Test
    void testDelete() throws Exception {
        var candidate = userRepository.save(User.builder()
                .username("candidate")
                .password("pass")
                .role(Role.ROLE_CANDIDATE)
                .build());

        var slot = slotRepository.save(Slot.builder()
                .begin(OffsetDateTime.parse("2026-04-17T12:00:00Z"))
                .end(OffsetDateTime.parse("2026-04-17T13:00:00Z"))
                .interviewer(user)
                .build());

        var subject = subjectRepository.save(Subject.builder().name("subject").build());

        var tasks = Set.of(
                taskRepository.save(Task.builder()
                        .difficulty(Difficulty.JUNIOR)
                        .subject(subject)
                        .statement("statement1")
                        .build()),
                taskRepository.save(Task.builder()
                        .difficulty(Difficulty.MIDDLE)
                        .subject(subject)
                        .statement("statement2")
                        .build()));

        var id = sessionRepository.save(Session.builder()
                .candidate(candidate)
                .slot(slot)
                .tasks(tasks)
                .build())
                .getId();

        mockMvc.perform(delete("/sessions/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority)))
                .andExpect(status().isNoContent());

        assertFalse(sessionRepository.existsById(id));
    }
}