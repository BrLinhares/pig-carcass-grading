package com.brlinhares.carcassgrading.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Runs the migrations on a real PostgreSQL and checks the role rules. Needs Docker; skipped
 * where Docker is not available.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@TestPropertySource(properties = "app.jwt.secret=test-secret-with-at-least-32-characters!!")
class ApiIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mvc;

    @Test
    void referenceDataIsSeeded() throws Exception {
        mvc.perform(get("/api/v1/pathologies").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(39))
                .andExpect(jsonPath("$[30].description").value("Pneumonia"));
        mvc.perform(get("/api/v1/organs").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(9));
    }

    @Test
    void requiresLogin() throws Exception {
        mvc.perform(get("/api/v1/batches")).andExpect(status().isUnauthorized());
    }

    @Test
    void gradingOperatorCannotManageUsers() throws Exception {
        mvc.perform(get("/api/v1/users")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_GRADING_OPERATOR"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void batchWithoutGtaIsRejected() throws Exception {
        String body = """
                {"number": "L-1", "farmId": 1, "date": "2026-12-03", "loadSize": 100}
                """;
        mvc.perform(post("/api/v1/batches").contentType(MediaType.APPLICATION_JSON).content(body)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_RECEPTION_OPERATOR"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void wrongPasswordGives401() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"nobody@example.com\", \"password\": \"wrong-password\"}"))
                .andExpect(status().isUnauthorized());
    }
}
