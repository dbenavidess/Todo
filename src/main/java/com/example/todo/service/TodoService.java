package com.example.todo.service;

import com.example.todo.web.dto.TodoCreateRequest;
import com.example.todo.web.dto.TodoResponse;
import com.example.todo.web.dto.TodoUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TodoService {
    TodoResponse create(TodoCreateRequest request);
    TodoResponse getById(Long id);
    Page<TodoResponse> list(String search, Pageable pageable);
    TodoResponse update(Long id, TodoUpdateRequest request);
    void delete(Long id);
}