package com.example.kanban.controller;

import com.example.kanban.entity.User;
import com.example.kanban.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.Valid;

@Tag(name = "Users", description = "Operaciones para gestionar usuarios")
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService){ this.userService = userService; }

    @Operation(summary = "Listar usuarios", description = "Devuelve todos los usuarios")
    @GetMapping
    public List<User> all(){ return userService.findAll(); }

    @Operation(summary = "Obtener usuario", description = "Obtiene un usuario por su UUID")
    @GetMapping("/{id}")
    public ResponseEntity<User> get(@PathVariable("id") @Parameter(description = "ID del usuario", required = true) UUID id){
        return userService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear usuario", description = "Crea un nuevo usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario creado"),
        @ApiResponse(responseCode = "400", description = "Bad Request: password must be at least 8 characters, or email/username already in use, or invalid email format")
    })
    @PostMapping
    public ResponseEntity<User> create(@Valid @RequestBody User u){
        User saved = userService.save(u);
        return ResponseEntity.created(URI.create("/api/users/" + saved.getId())).body(saved);
    }

    @Operation(summary = "Actualizar usuario", description = "Actualiza un usuario existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario actualizado"),
        @ApiResponse(responseCode = "400", description = "Bad Request: password must be at least 8 characters, or email/username already in use, or invalid email format"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<User> update(@PathVariable("id") @Parameter(description = "ID del usuario", required = true) UUID id, @Valid @RequestBody User u){
        return userService.findById(id).map(existing->{
            u.setId(existing.getId());
            return ResponseEntity.ok(userService.save(u));
        }).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar usuario", description = "Elimina un usuario por su ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") @Parameter(description = "ID del usuario", required = true) UUID id){
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
