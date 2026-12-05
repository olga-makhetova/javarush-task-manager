package com.olgamakhetova.taskmanager.task;

import com.olgamakhetova.taskmanager.user.User;
import com.olgamakhetova.taskmanager.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Проверяет REST-API задач целиком (контроллер, сервис, БД) на H2; пользователь подставляется заглушкой. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TaskControllerTest {

    private static final String ALICE = "alice@example.com";
    private static final String BOB = "bob@example.com";

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @BeforeEach
    void createUsers() {
        users.save(new User(ALICE, "Alice", "hash"));
        users.save(new User(BOB, "Bob", "hash"));
    }

    private String create(String email, String json) throws Exception {
        return mvc.perform(post("/api/tasks").with(user(email)).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
    }

    @Test
    void requiresAuthentication() throws Exception {
        mvc.perform(get("/api/tasks")).andExpect(status().isUnauthorized());
    }

    /** Создание возвращает 201, Location и статус TODO по умолчанию. */
    @Test
    void createsTaskWithDefaultStatus() throws Exception {
        mvc.perform(post("/api/tasks").with(user(ALICE)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Купить молоко\",\"dueDate\":\"2026-12-31\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.title").value("Купить молоко"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.dueDate").value("2026-12-31"));
    }

    @Test
    void rejectsInvalidRequest() throws Exception {
        mvc.perform(post("/api/tasks").with(user(ALICE)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").value("Название обязательно"));
    }

    /** Фильтры по статусу и сроку, а также изоляция: Bob не видит задачи Alice. */
    @Test
    void filtersTasksAndIsolatesUsers() throws Exception {
        create(ALICE, "{\"title\":\"A1\",\"status\":\"DONE\",\"dueDate\":\"2026-12-10\"}");
        create(ALICE, "{\"title\":\"A2\",\"status\":\"TODO\",\"dueDate\":\"2026-12-20\"}");
        create(ALICE, "{\"title\":\"A3\",\"status\":\"TODO\"}");
        create(BOB, "{\"title\":\"B1\"}");

        mvc.perform(get("/api/tasks").with(user(ALICE)))
                .andExpect(jsonPath("$.totalElements").value(3));
        mvc.perform(get("/api/tasks").with(user(ALICE)).param("status", "TODO"))
                .andExpect(jsonPath("$.totalElements").value(2));
        mvc.perform(get("/api/tasks").with(user(ALICE)).param("dueFrom", "2026-12-15").param("dueTo", "2026-12-31"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("A2"));
        mvc.perform(get("/api/tasks").with(user(BOB)))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("B1"));
    }

    @Test
    void rejectsBadQueryParameters() throws Exception {
        mvc.perform(get("/api/tasks").with(user(ALICE)).param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/tasks").with(user(ALICE)).param("size", "1000"))
                .andExpect(status().isBadRequest());
    }

    /** Обновление и удаление работают для владельца; чужая задача даёт 404. */
    @Test
    void updatesAndDeletesOnlyOwnTask() throws Exception {
        String body = create(ALICE, "{\"title\":\"Старое\"}");
        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");

        mvc.perform(put("/api/tasks/" + id).with(user(BOB)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Взлом\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/tasks/" + id).with(user(BOB))).andExpect(status().isNotFound());

        mvc.perform(put("/api/tasks/" + id).with(user(ALICE)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Новое\",\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Новое"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        mvc.perform(delete("/api/tasks/" + id).with(user(ALICE))).andExpect(status().isNoContent());
        mvc.perform(get("/api/tasks/" + id).with(user(ALICE))).andExpect(status().isNotFound());
    }
}
