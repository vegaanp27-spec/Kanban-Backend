package com.example.kanban.controller;

import com.example.kanban.entity.Task;
import com.example.kanban.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

@Tag(name = "Tasks", description = "Operaciones para gestionar tareas dentro de un proyecto")
@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
public class TaskController {
    private final TaskService taskService;
    public TaskController(TaskService taskService){ this.taskService = taskService; }

    @Operation(summary = "Listar tareas", description = "Devuelve todas las tareas de un proyecto")
    @GetMapping
    public List<Task> list(@PathVariable("projectId") @Parameter(description = "ID del proyecto", required = true) UUID projectId){ return taskService.findByProjectId(projectId); }

    @Operation(summary = "Obtener tarea", description = "Obtiene una tarea por su ID dentro de un proyecto")
    @GetMapping("/{id}")
    public ResponseEntity<Task> get(@PathVariable("projectId") @Parameter(description = "ID del proyecto", required = true) UUID projectId, @PathVariable("id") @Parameter(description = "ID de la tarea", required = true) UUID id){
        return taskService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear tarea", description = "Crea una nueva tarea en el proyecto indicado")
    @PostMapping
    public ResponseEntity<Task> create(@PathVariable("projectId") @Parameter(description = "ID del proyecto", required = true) UUID projectId, @RequestBody Task t){
        // caller should set project.id; simple check: set project reference with id to avoid extra query
        if(t.getProject()==null){ 
            com.example.kanban.entity.Project p = new com.example.kanban.entity.Project();
            p.setId(projectId);
            t.setProject(p);
        }
        Task saved = taskService.save(t);
        return ResponseEntity.created(URI.create("/api/projects/"+projectId+"/tasks/"+saved.getId())).body(saved);
    }

    @Operation(summary = "Actualizar tarea", description = "Actualiza una tarea existente")
    @PutMapping("/{id}")
    public ResponseEntity<Task> update(@PathVariable("projectId") @Parameter(description = "ID del proyecto", required = true) UUID projectId, @PathVariable("id") @Parameter(description = "ID de la tarea", required = true) UUID id, @RequestBody Task t){
        return taskService.findById(id).map(existing->{
            t.setId(existing.getId());
            // preserve project
            t.setProject(existing.getProject());
            return ResponseEntity.ok(taskService.save(t));
        }).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar tarea", description = "Elimina una tarea por su ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("projectId") @Parameter(description = "ID del proyecto", required = true) UUID projectId, @PathVariable("id") @Parameter(description = "ID de la tarea", required = true) UUID id){
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
