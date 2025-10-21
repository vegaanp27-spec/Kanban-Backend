package com.example.kanban.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(unique = true, nullable = false)
    @NotBlank
    @Schema(description = "Nombre de usuario único", example = "alice")
    private String username;

    @Column(unique = true, nullable = false)
    @NotBlank
    @Email(message = "Formato de email inválido")
    @Schema(description = "Email único y válido", format = "email", example = "alice@example.com")
    private String email;

    @Column(name = "password_hash", nullable = false)
    @NotBlank
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    @Schema(description = "Hash de la contraseña (mínimo 8 caracteres) — el backend valida la longitud mínima", example = "$2a$10$...", minLength = 8)
    private String passwordHash;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
}
