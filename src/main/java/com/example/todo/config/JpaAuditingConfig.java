package com.example.todo.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration @EnableJpaAuditing public class JpaAuditingConfig {
    // If you later add createdBy/updatedBy, define an AuditorAware bean here. }
}