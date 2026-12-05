package com.olgamakhetova.taskmanager.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Проверяет доступ к Actuator: состояние открыто всем, информация и метрики — только после входа. */
@SpringBootTest
@AutoConfigureMockMvc
class ActuatorTest {

    @Autowired
    MockMvc mvc;

    @Test
    void healthIsPublicWithoutDetails() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist());
    }

    @Test
    void infoAndMetricsRequireAuthentication() throws Exception {
        mvc.perform(get("/actuator/info")).andExpect(status().isUnauthorized());
        mvc.perform(get("/actuator/metrics")).andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedUserSeesInfoAndMetrics() throws Exception {
        mvc.perform(get("/actuator/info").with(user("olga@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.app.name").value("Task Manager"));
        mvc.perform(get("/actuator/metrics").with(user("olga@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.names").isArray());
    }
}
