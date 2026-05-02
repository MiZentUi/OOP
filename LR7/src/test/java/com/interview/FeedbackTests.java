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

import com.interview.entity.Feedback;
import com.interview.entity.Session;
import com.interview.entity.Skill;
import com.interview.entity.Slot;
import com.interview.entity.Subject;
import com.interview.entity.Task;
import com.interview.entity.Task.Difficulty;
import com.interview.entity.User;
import com.interview.entity.Feedback.Recomendation;
import com.interview.entity.Skill.Type;
import com.interview.entity.User.Role;
import com.interview.repository.FeedbackRepository;
import com.interview.repository.SessionRepository;
import com.interview.repository.SkillRepository;
import com.interview.repository.SlotRepository;
import com.interview.repository.SubjectRepository;
import com.interview.repository.TaskRepository;
import com.interview.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;

class FeedbackTests extends IntegrationTests {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private SkillRepository skillRepository;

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
        feedbackRepository.deleteAll();
        userRepository.deleteAll();
        slotRepository.deleteAll();
        taskRepository.deleteAll();
        subjectRepository.deleteAll();
        sessionRepository.deleteAll();
        skillRepository.deleteAll();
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

        var session = sessionRepository.save(Session.builder()
                .candidate(candidate)
                .slot(slot)
                .tasks(tasks)
                .build());

        var skills = Set.of(
                skillRepository.save(Skill.builder()
                        .type(Type.SOFT)
                        .name("skill1")
                        .build()),
                skillRepository.save(Skill.builder()
                        .type(Type.SOFT)
                        .name("skill2")
                        .build()));

        var content = new StringBuilder();

        content.append("{");
        content.append("\"session\": ").append(session.getId()).append(",");
        content.append("\"skills\": ").append(
                skills.stream().map(Skill::getId).map(String::valueOf)
                        .collect(Collectors.joining(", ", "[", "],")));
        content.append("\"recommendation\": \"hire\",");
        content.append("\"comment\": \"Some good staff\"");
        content.append("}");

        var result = mockMvc.perform(
                post("/feedback")
                        .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername()))
                                .authorities(authority))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content.toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.session.id").value(session.getId()))
                .andExpect(jsonPath("$.skills.length()").value(skills.size()))
                .andExpect(jsonPath("$.recommendation").value("hire"))
                .andExpect(jsonPath("$.comment").value("Some good staff"))
                .andReturn();

        int id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        assertTrue(feedbackRepository.existsById((long) id));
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

        var session = sessionRepository.save(Session.builder()
                .candidate(candidate)
                .slot(slot)
                .tasks(tasks)
                .build());

        var skills = Set.of(
                skillRepository.save(Skill.builder()
                        .type(Type.SOFT)
                        .name("skill1")
                        .build()),
                skillRepository.save(Skill.builder()
                        .type(Type.SOFT)
                        .name("skill2")
                        .build()));

        var id = feedbackRepository.save(Feedback.builder()
                .session(session)
                .skills(skills)
                .recommendation(Recomendation.HIRE)
                .comment("Some good staff")
                .build())
                .getId();

        mockMvc.perform(get("/feedback/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.session.id").value(session.getId()))
                .andExpect(jsonPath("$.skills.length()").value(skills.size()))
                .andExpect(jsonPath("$.recommendation").value("hire"))
                .andExpect(jsonPath("$.comment").value("Some good staff"));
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

        var session = sessionRepository.save(Session.builder()
                .candidate(candidate)
                .slot(slot)
                .tasks(tasks)
                .build());

        var skills = Set.of(
                skillRepository.save(Skill.builder()
                        .type(Type.SOFT)
                        .name("skill1")
                        .build()),
                skillRepository.save(Skill.builder()
                        .type(Type.SOFT)
                        .name("skill2")
                        .build()));

        feedbackRepository.save(Feedback.builder()
                .session(session)
                .skills(skills)
                .recommendation(Recomendation.HIRE)
                .comment("Some good staff")
                .build());

        feedbackRepository.save(Feedback.builder()
                .session(session)
                .skills(skills)
                .recommendation(Recomendation.HIRE)
                .comment("Some good staff")
                .build());

        mockMvc.perform(get("/feedback")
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

        var session = sessionRepository.save(Session.builder()
                .candidate(candidate)
                .slot(slot)
                .tasks(tasks)
                .build());

        var newSession = sessionRepository.save(Session.builder()
                .candidate(candidate)
                .slot(slot)
                .tasks(tasks)
                .build());

        var skills = Set.of(
                skillRepository.save(Skill.builder()
                        .type(Type.SOFT)
                        .name("skill1")
                        .build()),
                skillRepository.save(Skill.builder()
                        .type(Type.SOFT)
                        .name("skill2")
                        .build()));

        var id = feedbackRepository.save(Feedback.builder()
                .session(session)
                .skills(skills)
                .recommendation(Recomendation.HIRE)
                .comment("Some good staff")
                .build())
                .getId();

        var content = new StringBuilder();

        content.append("{");
        content.append("\"session\": ").append(newSession.getId()).append(",");
        content.append("\"skills\": ").append(
                skills.stream().map(Skill::getId).map(String::valueOf)
                        .collect(Collectors.joining(", ", "[", "],")));
        content.append("\"recommendation\": \"no_hire\",");
        content.append("\"comment\": \"Some bad staff\"");
        content.append("}");

        mockMvc.perform(put("/feedback/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority))
                .contentType(MediaType.APPLICATION_JSON)
                .content(content.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.session.id").value(newSession.getId()))
                .andExpect(jsonPath("$.skills.length()").value(skills.size()))
                .andExpect(jsonPath("$.recommendation").value("no_hire"))
                .andExpect(jsonPath("$.comment").value("Some bad staff"));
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

        var session = sessionRepository.save(Session.builder()
                .candidate(candidate)
                .slot(slot)
                .tasks(tasks)
                .build());

        var skills = Set.of(
                skillRepository.save(Skill.builder()
                        .type(Type.SOFT)
                        .name("skill1")
                        .build()),
                skillRepository.save(Skill.builder()
                        .type(Type.SOFT)
                        .name("skill2")
                        .build()));

        var id = feedbackRepository.save(Feedback.builder()
                .session(session)
                .skills(skills)
                .recommendation(Recomendation.HIRE)
                .comment("Some good staff")
                .build())
                .getId();

        mockMvc.perform(delete("/feedback/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority)))
                .andExpect(status().isNoContent());

        assertFalse(feedbackRepository.existsById(id));
    }
}