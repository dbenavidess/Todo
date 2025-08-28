package com.example.todo.web;

import com.example.todo.service.TodoService;
import com.example.todo.web.dto.TodoCreateRequest;
import com.example.todo.web.dto.TodoResponse;
import com.example.todo.web.dto.TodoUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    // Create
    @PostMapping(consumes = "application/json", produces = "application/json")
    public ResponseEntity<TodoResponse> createTodo(
            @Valid @RequestBody TodoCreateRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        TodoResponse created = todoService.create(request);
        return ResponseEntity
                .created(uriBuilder.path("/api/v1/todos/{id}").buildAndExpand(created.getId()).toUri())
                .body(created);
    }

    // Read by ID
    @GetMapping(value = "/{id}", produces = "application/json")
    public TodoResponse getTodo(@PathVariable Long id) {
        return todoService.getById(id);
    }

    // List with optional search, pagination, and sorting
    @GetMapping(produces = "application/json")
    public Page<TodoResponse> listTodos(
            @RequestParam(name = "search", required = false) String search,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return todoService.list(search, pageable);
    }

    // Update
    @PutMapping(value = "/{id}", consumes = "application/json", produces = "application/json")
    public TodoResponse updateTodo(
            @PathVariable Long id,
            @Valid @RequestBody TodoUpdateRequest request
    ) {
        return todoService.update(id, request);
    }

    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
        todoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}