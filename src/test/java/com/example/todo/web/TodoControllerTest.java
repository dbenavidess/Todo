package com.example.todo.web;

import com.example.todo.service.TodoService;
import com.example.todo.web.dto.TodoCreateRequest;
import com.example.todo.web.dto.TodoResponse;
import com.example.todo.web.dto.TodoUpdateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.containsString; // only import what we need from Hamcrest
import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull; // use isNull() instead of eq(null)
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TodoController.class)
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TodoService todoService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createTodo_returns201WithLocation() throws Exception {
        TodoResponse response = new TodoResponse(10L, "New", "D", Instant.now(), Instant.now());
        given(todoService.create(any(TodoCreateRequest.class))).willReturn(response);

        String body = """
        {
          "title": "New",
          "description": "D"
        }
        """;

        mockMvc.perform(post("/api/v1/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/todos/10")))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("New"));
    }

    @Test
    void createTodo_validationError_returns400() throws Exception {
        String body = """
        {
          "description": "Only description"
        }
        """;

        mockMvc.perform(post("/api/v1/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTodo_returns200() throws Exception {
        TodoResponse response = new TodoResponse(1L, "A", "B", Instant.now(), Instant.now());
        given(todoService.getById(1L)).willReturn(response);

        mockMvc.perform(get("/api/v1/todos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("A"));
    }

    @Test
    void listTodos_returnsPagedResponse() throws Exception {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("createdAt").descending());
        TodoResponse r = new TodoResponse(1L, "A", "B", Instant.now(), Instant.now());
        Page<TodoResponse> page = new PageImpl<>(List.of(r), pageable, 1);
        given(todoService.list(isNull(), any(Pageable.class))).willReturn(page);

        mockMvc.perform(get("/api/v1/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void updateTodo_returns200() throws Exception {
        TodoResponse response = new TodoResponse(1L, "Updated", "New desc", Instant.now(), Instant.now());
        given(todoService.update(eq(1L), any(TodoUpdateRequest.class))).willReturn(response);

        String body = """
        {
          "title": "Updated",
          "description": "New desc"
        }
        """;

        mockMvc.perform(put("/api/v1/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"));
    }

    @Test
    void deleteTodo_returns204() throws Exception {
        mockMvc.perform(delete("/api/v1/todos/1"))
                .andExpect(status().isNoContent());
    }
}