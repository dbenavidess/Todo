package com.example.todo.service.impl;

import com.example.todo.exception.ResourceNotFoundException;
import com.example.todo.model.Todo;
import com.example.todo.repository.TodoRepository;
import com.example.todo.service.TodoService;
import com.example.todo.web.dto.TodoCreateRequest;
import com.example.todo.web.dto.TodoResponse;
import com.example.todo.web.dto.TodoUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TodoServiceImpl implements TodoService {

    private final TodoRepository todoRepository;

    public TodoServiceImpl(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @Override
    @Transactional
    public TodoResponse create(TodoCreateRequest request) {
        Todo entity = new Todo(request.getTitle(), request.getDescription());
        Todo saved = todoRepository.save(entity);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TodoResponse getById(Long id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo not found with id " + id));
        return toResponse(todo);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TodoResponse> list(String search, Pageable pageable) {
        Page<Todo> page;
        if (search == null || search.isBlank()) {
            page = todoRepository.findAll(pageable);
        } else {
            page = todoRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    search, search, pageable
            );
        }
        return page.map(this::toResponse);
    }

    @Override
    @Transactional
    public TodoResponse update(Long id, TodoUpdateRequest request) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo not found with id " + id));

        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());

        Todo saved = todoRepository.save(todo);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!todoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Todo not found with id " + id);
        }
        todoRepository.deleteById(id);
    }

    private TodoResponse toResponse(Todo entity) {
        return new TodoResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
