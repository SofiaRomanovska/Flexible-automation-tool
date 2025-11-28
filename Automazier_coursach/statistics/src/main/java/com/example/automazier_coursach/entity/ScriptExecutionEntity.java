package com.example.automazier_coursach.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * JPA Entity для таблиці script_executions
 * Зберігає історію виконань скриптів
 */
@Entity
@Table(name = "script_executions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScriptExecutionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "script_id", nullable = false)
    private String scriptId;

    @Column(name = "script_name", nullable = false)
    private String scriptName;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "status", nullable = false, length = 50)
    private String status;  // SUCCESS або ERROR

    @Column(name = "comment", length = 500)
    private String comment;
}
