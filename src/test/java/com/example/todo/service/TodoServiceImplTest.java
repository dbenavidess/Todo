package com.example.todo.service;

import com.example.todo.exception.ResourceNotFoundException;
import com.example.todo.model.Todo;
import com.example.todo.repository.TodoRepository;
import com.example.todo.service.impl.TodoServiceImpl;
import com.example.todo.web.dto.TodoCreateRequest;
import com.example.todo.web.dto.TodoResponse;
import com.example.todo.web.dto.TodoUpdateRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoServiceImplTest {

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private TodoServiceImpl service;

    private Todo sampleEntity;

    @BeforeEach
    void setUp() {
        sampleEntity = new Todo("Title", "Desc");
        sampleEntity.setId(1L);
        sampleEntity.setCreatedAt(Instant.parse("2024-01-01T00:00:00Z"));
        sampleEntity.setUpdatedAt(Instant.parse("2024-01-01T00:00:00Z"));
    }

    @Test
    void create_shouldSaveAndReturnResponse() {
        TodoCreateRequest req = new TodoCreateRequest();
        req.setTitle("New");
        req.setDescription("D");

        when(todoRepository.save(any(Todo.class))).thenAnswer(inv -> {
            Todo e = inv.getArgument(0);
            e.setId(10L);
            e.setCreatedAt(Instant.now());
            e.setUpdatedAt(Instant.now());
            return e;
        });

        TodoResponse res = service.create(req);

        assertThat(res.getId()).isEqualTo(10L);
        assertThat(res.getTitle()).isEqualTo("New");
        verify(todoRepository).save(any(Todo.class));
    }

    @Test
    void getById_found_returnsResponse() {
        when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleEntity));

        TodoResponse res = service.getById(1L);

        assertThat(res.getId()).isEqualTo(1L);
        assertThat(res.getTitle()).isEqualTo("Title");
    }

    @Test
    void getById_notFound_throws() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void list_withoutSearch_usesFindAllAndMapsPage() {
        Pageable pageable = PageRequest.of(0, 2, Sort.by("createdAt").descending());
        when(todoRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(sampleEntity), pageable, 1));

        Page<TodoResponse> page = service.list(null, pageable);

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getId()).isEqualTo(1L);
        verify(todoRepository).findAll(pageable);
    }

    @Test
    void list_withSearch_usesCustomFinder() {
        Pageable pageable = PageRequest.of(0, 5);
        when(todoRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(eq("ti"), eq("ti"), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(sampleEntity), pageable, 1));

        Page<TodoResponse> page = service.list("ti", pageable);

        assertThat(page.getContent()).hasSize(1);
        verify(todoRepository).findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase("ti", "ti", pageable);
    }

    @Test
    void update_found_updatesAndSaves() {
        when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleEntity));
        when(todoRepository.save(any(Todo.class))).thenAnswer(inv -> inv.getArgument(0));

        TodoUpdateRequest req = new TodoUpdateRequest();
        req.setTitle("Updated");
        req.setDescription("New desc");

        TodoResponse res = service.update(1L, req);

        assertThat(res.getTitle()).isEqualTo("Updated");
        assertThat(res.getDescription()).isEqualTo("New desc");
        verify(todoRepository).save(any(Todo.class));
    }

    @Test
    void update_notFound_throws() {
        when(todoRepository.findById(123L)).thenReturn(Optional.empty());

        TodoUpdateRequest req = new TodoUpdateRequest();
        req.setTitle("x");
        req.setDescription("y");

        assertThatThrownBy(() -> service.update(123L, req))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_found_deletes() {
        when(todoRepository.existsById(1L)).thenReturn(true);
        doNothing().when(todoRepository).deleteById(1L);

        service.delete(1L);

        verify(todoRepository).deleteById(1L);
    }

    @Test
    void delete_notFound_throws() {
        when(todoRepository.existsById(9L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(9L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}