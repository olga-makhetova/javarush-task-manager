package com.olgamakhetova.taskmanager.security;

import com.olgamakhetova.taskmanager.user.User;
import com.olgamakhetova.taskmanager.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/** Проверяет, что каждый запрос попадает в лог: и успешный, и отклонённый без токена. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class RequestLoggingTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Test
    void logsAnonymousRejectedRequest(CapturedOutput output) throws Exception {
        mvc.perform(get("/api/tasks"));

        assertThat(output).contains("GET /api/tasks -> 401").contains("user=anonymous");
    }

    @Test
    void logsAuthenticatedRequestWithUser(CapturedOutput output) throws Exception {
        users.save(new User("olga@example.com", "Olga", "hash"));

        mvc.perform(get("/api/tasks?status=TODO").with(user("olga@example.com")));

        assertThat(output).contains("GET /api/tasks?status=TODO -> 200").contains("user=olga@example.com");
    }
}
