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

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.interview.entity.Subject;
import com.interview.entity.Task;
import com.interview.entity.Task.Difficulty;
import com.interview.entity.User;
import com.interview.entity.User.Role;
import com.interview.repository.SubjectRepository;
import com.interview.repository.TaskRepository;
import com.interview.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;

class TasksTests extends IntegrationTests {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private SubjectRepository subjectRepository;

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
        taskRepository.deleteAll();
        subjectRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void testCreate() throws Exception {
        var content = """
                {
                    "difficulty": "junior",
                    "subject": "Tree structures",
                    "statement": "Write BFS program"
                }
                """;

        var result = mockMvc.perform(
                post("/tasks")
                        .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername()))
                                .authorities(authority))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.difficulty").value("junior"))
                .andExpect(jsonPath("$.subject").value("Tree structures"))
                .andExpect(jsonPath("$.statement").value("Write BFS program"))
                .andReturn();

        int id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        assertTrue(taskRepository.existsById((long) id));
    }

    @Test
    void testGetAll() throws Exception {
        var subject = subjectRepository.save(Subject.builder().name("subject").build());

        taskRepository.save(Task.builder()
                .difficulty(Difficulty.JUNIOR)
                .subject(subject)
                .statement("statement1")
                .build())
                .getId();

        taskRepository.save(Task.builder()
                .difficulty(Difficulty.MIDDLE)
                .subject(subject)
                .statement("statement2")
                .build())
                .getId();

        mockMvc.perform(get("/tasks")
                .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testUpdate() throws Exception {
        var subject = subjectRepository.save(Subject.builder().name("subject").build());

        var id = taskRepository.save(Task.builder()
                .difficulty(Difficulty.JUNIOR)
                .subject(subject)
                .statement("statement")
                .build())
                .getId();

        var content = """
                {
                    "difficulty": "junior",
                    "subject": "Tree structures",
                    "statement": "Write BFS program"
                }
                """;

        mockMvc.perform(put("/tasks/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority))
                .contentType(MediaType.APPLICATION_JSON)
                .content(content))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.difficulty").value("junior"))
                .andExpect(jsonPath("$.subject").value("Tree structures"))
                .andExpect(jsonPath("$.statement").value("Write BFS program"));
    }

    @Test
    void testDelete() throws Exception {
        var subject = subjectRepository.save(Subject.builder().name("subject").build());

        var id = taskRepository.save(Task.builder()
                .difficulty(Difficulty.JUNIOR)
                .subject(subject)
                .statement("statement")
                .build())
                .getId();

        mockMvc.perform(delete("/tasks/{id}", id)
                .with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority)))
                .andExpect(status().isNoContent());

        assertFalse(taskRepository.existsById(id));
    }
}
