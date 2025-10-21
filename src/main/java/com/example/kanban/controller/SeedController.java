package com.example.kanban.controller;

import com.example.kanban.entity.*;
import com.example.kanban.repository.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Seed", description = "Endpoint para poblar datos de ejemplo (uso local)")
@RestController
@RequestMapping("/api/seed")
public class SeedController {
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final CommentRepository commentRepository;

    public SeedController(UserRepository userRepository, ProjectRepository projectRepository, TaskRepository taskRepository, CommentRepository commentRepository){
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
    }

    @Operation(summary = "Poblar datos de ejemplo", description = "Inserta usuarios, proyectos, tareas y comentarios de ejemplo. Usar solo en entorno local de desarrollo.")
    @PostMapping
    public String seed(){
        // users (fixed uuids to match earlier inserts)
        User alice = User.builder().id(UUID.fromString("11111111-1111-1111-1111-111111111111")).username("alice").email("alice@example.com").passwordHash("$2a$10$EXAMPLEHASHALICE").fullName("Alicia Pérez").build();
        User bob = User.builder().id(UUID.fromString("22222222-2222-2222-2222-222222222222")).username("bob").email("bob@example.com").passwordHash("$2a$10$EXAMPLEHASHBOB").fullName("Roberto Gómez").build();
        userRepository.save(alice); userRepository.save(bob);

        Project alpha = Project.builder().id(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")).name("Proyecto Alpha").description("Proyecto de ejemplo Alpha").owner(alice).build();
        Project beta = Project.builder().id(UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb")).name("Proyecto Beta").description("Proyecto de ejemplo Beta").owner(bob).build();
        projectRepository.save(alpha); projectRepository.save(beta);

        // tasks
        taskRepository.save(Task.builder().project(alpha).title("Configurar repositorio").description("Crear repo y pipeline CI").status(TaskStatus.TODO).priority(TaskPriority.HIGH).assignee(alice).dueDate(LocalDate.parse("2025-11-01")).build());
        taskRepository.save(Task.builder().project(alpha).title("Diseñar API").description("Especificar endpoints REST").status(TaskStatus.IN_PROGRESS).priority(TaskPriority.HIGH).assignee(bob).dueDate(LocalDate.parse("2025-11-05")).build());
        taskRepository.save(Task.builder().project(alpha).title("Crear entidad Task").description("Modelado JPA y migración").status(TaskStatus.TODO).priority(TaskPriority.MEDIUM).dueDate(LocalDate.parse("2025-11-10")).build());
        taskRepository.save(Task.builder().project(alpha).title("Frontend: tablero").description("Mockups Kanban").status(TaskStatus.TODO).priority(TaskPriority.LOW).dueDate(LocalDate.parse("2025-11-12")).build());
        taskRepository.save(Task.builder().project(beta).title("Configurar BD").description("Provisionar Postgres y usuarios").status(TaskStatus.IN_PROGRESS).priority(TaskPriority.HIGH).assignee(bob).dueDate(LocalDate.parse("2025-10-30")).build());
        taskRepository.save(Task.builder().project(beta).title("Integración OAuth").description("Login y seguridad").status(TaskStatus.TODO).priority(TaskPriority.HIGH).assignee(alice).dueDate(LocalDate.parse("2025-11-07")).build());
        taskRepository.save(Task.builder().project(beta).title("Crear endpoints tareas").description("CRUD tareas").status(TaskStatus.IN_PROGRESS).priority(TaskPriority.MEDIUM).assignee(bob).dueDate(LocalDate.parse("2025-11-02")).build());
        taskRepository.save(Task.builder().project(beta).title("Tests e2e").description("Pruebas de flujo principal").status(TaskStatus.TODO).priority(TaskPriority.LOW).dueDate(LocalDate.parse("2025-11-20")).build());
        taskRepository.save(Task.builder().project(alpha).title("Asignar prioridades").description("Revisión backlog").status(TaskStatus.DONE).priority(TaskPriority.MEDIUM).assignee(alice).dueDate(LocalDate.parse("2025-10-25")).build());
        taskRepository.save(Task.builder().project(beta).title("Documentación").description("README y runbook").status(TaskStatus.TODO).priority(TaskPriority.LOW).dueDate(LocalDate.parse("2025-11-30")).build());

        // comments (attach to some tasks)
        Task t1 = taskRepository.findByProjectId(alpha.getId()).stream().filter(t->t.getTitle().contains("Diseñar API")).findFirst().orElse(null);
        if(t1!=null){
            commentRepository.save(Comment.builder().task(t1).author(alice).content("Revisar requerimientos iniciales").build());
        }
        Task t2 = taskRepository.findByProjectId(beta.getId()).stream().filter(t->t.getTitle().contains("Crear endpoints tareas")).findFirst().orElse(null);
        if(t2!=null){
            commentRepository.save(Comment.builder().task(t2).author(bob).content("Voy a tomar esta tarea mañana").build());
        }

        return "seeded";
    }
}
