package com.example.kanban.controller;

import com.example.kanban.entity.Project;
import com.example.kanban.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

@Tag(name = "Projects", description = "Operaciones para gestionar proyectos")
@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService projectService;
    public ProjectController(ProjectService projectService){ this.projectService = projectService; }

    @Operation(summary = "Listar proyectos", description = "Devuelve todos los proyectos del usuario actual (X-User-Id)")
    @GetMapping
    public List<Project> all(@RequestHeader("X-User-Id") @Parameter(description = "UUID del usuario que realiza la petición") UUID currentUserId){
        return projectService.findAllForUser(currentUserId);
    }

    @Operation(summary = "Obtener proyecto", description = "Obtiene un proyecto por su UUID si el usuario es miembro")
    @GetMapping("/{id}")
    public ResponseEntity<Project> get(@PathVariable("id") @Parameter(description = "ID del proyecto", required = true) UUID id,
                                       @RequestHeader("X-User-Id") @Parameter(description = "UUID del usuario que realiza la petición") UUID currentUserId){
        var projOpt = projectService.findById(id);
        if(projOpt.isEmpty()) return ResponseEntity.notFound().build();
        var proj = projOpt.get();
        var visibleOpt = projectService.findByIdForUser(id, currentUserId);
        if(visibleOpt.isEmpty()) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.ok(proj);
    }

    @Operation(summary = "Crear proyecto", description = "Crea un nuevo proyecto. El usuario X-User-Id será el owner si no se indica otro")
    @PostMapping
    public ResponseEntity<Project> create(@RequestHeader("X-User-Id") @Parameter(description = "UUID del usuario que crea el proyecto") UUID currentUserId, @Valid @RequestBody Project p){
        Project saved = projectService.save(p, currentUserId);
        return ResponseEntity.created(URI.create("/api/projects/" + saved.getId())).body(saved);
    }

    @Operation(summary = "Actualizar proyecto", description = "Actualiza un proyecto (requiere ser miembro)")
    @PutMapping("/{id}")
    public ResponseEntity<Project> update(@PathVariable("id") @Parameter(description = "ID del proyecto", required = true) UUID id,
                                          @RequestHeader("X-User-Id") @Parameter(description = "UUID del usuario que realiza la petición") UUID currentUserId,
                                          @Valid @RequestBody Project p){
        var projOpt = projectService.findByIdForUser(id, currentUserId);
        if(projOpt.isEmpty()){
            // either not found or not a member -> check which
            if(projectService.findById(id).isEmpty()) return ResponseEntity.notFound().build();
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        p.setId(id);
        return ResponseEntity.ok(projectService.save(p));
    }

    @Operation(summary = "Eliminar proyecto", description = "Elimina un proyecto (solo owner)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") @Parameter(description = "ID del proyecto", required = true) UUID id,
                                       @RequestHeader("X-User-Id") @Parameter(description = "UUID del usuario que realiza la petición") UUID currentUserId){
        var projOpt = projectService.findById(id);
        if(projOpt.isEmpty()) return ResponseEntity.notFound().build();
        var proj = projOpt.get();
        if(proj.getOwner()==null || !proj.getOwner().getId().equals(currentUserId)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        projectService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Agregar miembro", description = "Agrega un miembro al proyecto (solo owner)")
    @PostMapping("/{id}/members")
    public ResponseEntity<Void> addMember(@PathVariable("id") UUID projectId,
                                          @RequestHeader("X-User-Id") UUID requestorId,
                                          @RequestParam("memberId") UUID memberId){
        projectService.addMember(projectId, requestorId, memberId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Operation(summary = "Remover miembro", description = "Remueve un miembro del proyecto (solo owner)")
    @DeleteMapping("/{id}/members/{memberId}")
    public ResponseEntity<Void> removeMember(@PathVariable("id") UUID projectId,
                                             @RequestHeader("X-User-Id") UUID requestorId,
                                             @PathVariable("memberId") UUID memberId){
        projectService.removeMember(projectId, requestorId, memberId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
