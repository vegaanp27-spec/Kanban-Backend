package com.example.kanban.controller;

import com.example.kanban.entity.Comment;
import com.example.kanban.service.CommentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

@Tag(name = "Comments", description = "Operaciones para gestionar comentarios en tareas")
@RestController
@RequestMapping("/api/tasks/{taskId}/comments")
public class CommentController {
    private final CommentService commentService;
    public CommentController(CommentService commentService){ this.commentService = commentService; }

    @Operation(summary = "Listar comentarios", description = "Devuelve todos los comentarios de una tarea")
    @GetMapping
    public List<Comment> list(@PathVariable("taskId") @Parameter(description = "ID de la tarea", required = true) UUID taskId){ return commentService.findByTaskId(taskId); }

    @Operation(summary = "Obtener comentario", description = "Obtiene un comentario por su ID dentro de una tarea")
    @GetMapping("/{id}")
    public ResponseEntity<Comment> get(@PathVariable("taskId") @Parameter(description = "ID de la tarea", required = true) UUID taskId, @PathVariable("id") @Parameter(description = "ID del comentario", required = true) UUID id){
        return commentService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear comentario", description = "Crea un nuevo comentario asociado a la tarea indicada")
    @PostMapping
    public ResponseEntity<Comment> create(@PathVariable("taskId") @Parameter(description = "ID de la tarea", required = true) UUID taskId, @RequestBody Comment c){
        if(c.getTask()==null){
            com.example.kanban.entity.Task t = new com.example.kanban.entity.Task();
            t.setId(taskId);
            c.setTask(t);
        }
        Comment saved = commentService.save(c);
        return ResponseEntity.created(URI.create("/api/tasks/"+taskId+"/comments/"+saved.getId())).body(saved);
    }

    @Operation(summary = "Eliminar comentario", description = "Elimina un comentario por su ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("taskId") @Parameter(description = "ID de la tarea", required = true) UUID taskId, @PathVariable("id") @Parameter(description = "ID del comentario", required = true) UUID id){
        commentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
