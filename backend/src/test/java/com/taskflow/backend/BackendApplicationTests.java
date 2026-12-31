package com.taskflow.backend;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.jayway.jsonpath.JsonPath;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class BackendApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Container
	static final PostgreSQLContainer postgres =
			new PostgreSQLContainer("postgres:18-alpine")
					.withDatabaseName("taskflow_test")
					.withUsername("testuser")
					.withPassword("testpassword");

	@DynamicPropertySource
	static void configureProperties(
			DynamicPropertyRegistry registry
	) {

		registry.add(
				"spring.datasource.url",
				postgres::getJdbcUrl
		);

		registry.add(
				"spring.datasource.username",
				postgres::getUsername
		);

		registry.add(
				"spring.datasource.password",
				postgres::getPassword
		);

		registry.add(
				"spring.flyway.url",
				postgres::getJdbcUrl
		);

		registry.add(
				"spring.flyway.user",
				postgres::getUsername
		);

		registry.add(
				"spring.flyway.password",
				postgres::getPassword
		);
	}

	private String uniqueUsername() {

		return "user" + UUID.randomUUID()
				.toString()
				.replace("-", "")
				.substring(0, 12);
	}

	private String registrationJson(
			String username,
			String email
	) {

		return """
            {
                "username": "%s",
                "email": "%s",
                "password": "TestPassword123!",
                "firstName": "Test",
                "lastName": "User"
            }
            """.formatted(username, email);
	}

	private void register(
			String username,
			String email
	) throws Exception {

		mockMvc.perform(
						post("/api/auth/register")
								.contentType(MediaType.APPLICATION_JSON)
								.content(registrationJson(username, email))
				)
				.andExpect(status().is2xxSuccessful());
	}

	private String createAuthenticatedUser() throws Exception {

		String username = uniqueUsername();
		String email = username + "@example.com";

		register(username, email);

		String response = mockMvc.perform(
						post("/api/auth/login")
								.contentType(MediaType.APPLICATION_JSON)
								.content("""
                                    {
                                        "email": "%s",
                                        "password": "TestPassword123!"
                                    }
                                    """.formatted(email))
				)
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();

		return JsonPath.read(response, "$.accessToken");
	}

	private String projectJson() {

		return """
            {
                "name": "Integration Test Project",
                "description": "Created by integration test",
                "dueDate": "2099-12-31"
            }
            """;
	}

	private Long createProject(String token) throws Exception {

		String response = mockMvc.perform(
						post("/api/projects")
								.header("Authorization", "Bearer " + token)
								.contentType(MediaType.APPLICATION_JSON)
								.content(projectJson())
				)
				.andExpect(status().is2xxSuccessful())
				.andReturn()
				.getResponse()
				.getContentAsString();

		Number id = JsonPath.read(response, "$.id");

		return id.longValue();
	}

	@Test
	void shouldRegisterAndLogin() throws Exception {

		String username = uniqueUsername();
		String email = username + "@example.com";

		register(username, email);

		mockMvc.perform(
						post("/api/auth/login")
								.contentType(MediaType.APPLICATION_JSON)
								.content("""
                                    {
                                        "email": "%s",
                                        "password": "TestPassword123!"
                                    }
                                    """.formatted(email))
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andExpect(jsonPath("$.user.email").value(email))
				.andExpect(jsonPath("$.user.password").doesNotExist());
	}

	@Test
	void shouldRejectDuplicateRegistration() throws Exception {

		String username = uniqueUsername();
		String email = username + "@example.com";

		register(username, email);

		mockMvc.perform(
						post("/api/auth/register")
								.contentType(MediaType.APPLICATION_JSON)
								.content(registrationJson(username, email))
				)
				.andExpect(status().isConflict());
	}

	@Test
	void shouldRejectInvalidPassword() throws Exception {

		String username = uniqueUsername();
		String email = username + "@example.com";

		register(username, email);

		mockMvc.perform(
						post("/api/auth/login")
								.contentType(MediaType.APPLICATION_JSON)
								.content("""
                                    {
                                        "email": "%s",
                                        "password": "WrongPassword123!"
                                    }
                                    """.formatted(email))
				)
				.andExpect(status().isUnauthorized());
	}

	@Test
	void shouldRejectUnauthenticatedRequest() throws Exception {

		mockMvc.perform(get("/api/projects"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void shouldRejectInvalidToken() throws Exception {

		mockMvc.perform(
						get("/api/projects")
								.header(
										"Authorization",
										"Bearer invalid-token"
								)
				)
				.andExpect(status().isUnauthorized());
	}

	@Test
	void shouldCreateProject() throws Exception {

		String token = createAuthenticatedUser();

		mockMvc.perform(
						post("/api/projects")
								.header("Authorization", "Bearer " + token)
								.contentType(MediaType.APPLICATION_JSON)
								.content(projectJson())
				)
				.andExpect(status().is2xxSuccessful())
				.andExpect(jsonPath("$.id").isNotEmpty())
				.andExpect(jsonPath("$.name")
						.value("Integration Test Project"))
				.andExpect(jsonPath("$.currentUserRole")
						.value("OWNER"));
	}

	@Test
	void shouldRejectAccessToForeignProject() throws Exception {

		String ownerToken = createAuthenticatedUser();
		String outsiderToken = createAuthenticatedUser();

		Long projectId = createProject(ownerToken);

		mockMvc.perform(
						get("/api/projects/{id}", projectId)
								.header(
										"Authorization",
										"Bearer " + ownerToken
								)
				)
				.andExpect(status().isOk());

		mockMvc.perform(
						get("/api/projects/{id}", projectId)
								.header(
										"Authorization",
										"Bearer " + outsiderToken
								)
				)
				.andExpect(status().isForbidden());
	}

	@Test
	void shouldReturnUserDashboard() throws Exception {

		String token = createAuthenticatedUser();

		createProject(token);

		mockMvc.perform(
						get("/api/dashboard")
								.header("Authorization", "Bearer " + token)
				)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalProjects").value(1))
				.andExpect(jsonPath("$.totalTasks").value(0))
				.andExpect(jsonPath("$.completedTasks").value(0))
				.andExpect(jsonPath("$.overdueTasks").value(0));
	}

	@Test
	void shouldExposeOpenApiDocumentation() throws Exception {

		mockMvc.perform(get("/v3/api-docs"))

				.andExpect(status().isOk())

				.andExpect(jsonPath("$.info.title")
						.value("TaskFlow REST API"))

				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type")
						.value("http"))

				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme")
						.value("bearer"))

				.andExpect(jsonPath("$.paths['/api/auth/login']")
						.exists())

				.andExpect(jsonPath("$.paths['/api/projects']")
						.exists());
	}

	@Test
	void contextLoads() {
	}
}