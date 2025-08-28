package com.example.todo.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TodoEqualityTest {

    @Test
    void equals_sameId_true() {
        Todo a = new Todo("t", "d");
        a.setId(1L);
        Todo b = new Todo("x", "y");
        b.setId(1L);

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void equals_differentId_false() {
        Todo a = new Todo("t", "d");
        a.setId(1L);
        Todo b = new Todo("x", "y");
        b.setId(2L);

        assertThat(a).isNotEqualTo(b);
    }

    @Test
    void equals_nullId_false() {
        Todo a = new Todo("t", "d");
        Todo b = new Todo("x", "y");
        b.setId(2L);

        assertThat(a).isNotEqualTo(b);
    }
}