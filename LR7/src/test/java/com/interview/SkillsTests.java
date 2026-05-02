package com.interview;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.springframework.test.web.servlet.MockMvc;

import com.interview.entity.Skill;
import com.interview.entity.Skill.Type;
import com.interview.entity.User;
import com.interview.entity.User.Role;
import com.interview.repository.SkillRepository;
import com.interview.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;

class SkillsTests extends IntegrationTests {

	@Autowired
	private SkillRepository skillRepository;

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
		skillRepository.deleteAll();
		userRepository.deleteAll();
	}

	@Test
	void testCreate() throws Exception {
		var content = """
				{
				    "type": "soft",
				    "name": "Problem solving"
				}
				""";

		var result = mockMvc.perform(
				post("/skills")
						.with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername()))
								.authorities(authority))
						.contentType(MediaType.APPLICATION_JSON)
						.content(content))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.type").value("soft"))
				.andExpect(jsonPath("$.name").value("Problem solving"))
				.andReturn();

		int id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

		assertTrue(skillRepository.existsById((long) id));
	}

	@Test
	void testGetAll() throws Exception {
		skillRepository.save(Skill.builder()
				.type(Type.SOFT)
				.name("skill1")
				.build())
				.getId();

		skillRepository.save(Skill.builder()
				.type(Type.SOFT)
				.name("skill2")
				.build())
				.getId();

		mockMvc.perform(get("/skills")
				.with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2));
	}

	@Test
	void testGetById() throws Exception {
		var id = skillRepository.save(Skill.builder()
				.type(Type.SOFT)
				.name("Problem solving")
				.build())
				.getId();

		mockMvc.perform(get("/skills/{id}", id)
				.with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.type").value("soft"))
				.andExpect(jsonPath("$.name").value("Problem solving"));
	}

	@Test
	void testDelete() throws Exception {
		var id = skillRepository.save(Skill.builder()
				.type(Type.SOFT)
				.name("Problem solving")
				.build())
				.getId();

		mockMvc.perform(delete("/skills/{id}", id)
				.with(jwt().jwt(jwt -> jwt.claim("sub", user.getUsername())).authorities(authority)))
				.andExpect(status().isNoContent());

		assertFalse(skillRepository.existsById(id));
	}
}
