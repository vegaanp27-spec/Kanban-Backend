package com.example.kanban.service;

import com.example.kanban.entity.Task;
import com.example.kanban.repository.TaskRepository;
import com.example.kanban.repository.ProjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository){ this.taskRepository = taskRepository; this.projectRepository = projectRepository; }

    public List<Task> findAll(){ return taskRepository.findAll(); }
    public List<Task> findByProjectId(UUID projectId){ return taskRepository.findByProjectId(projectId); }
    public Optional<Task> findById(UUID id){ return taskRepository.findById(id); }
    public Task save(Task t){
        // ensure project exists
        if(t.getProject()==null || t.getProject().getId()==null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "task must belong to a project");
        }
        UUID projectId = t.getProject().getId();
        var projOpt = projectRepository.findById(projectId);
        if(projOpt.isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "project not found");
        }
        var proj = projOpt.get();
        // ensure status and priority are set (defaults in entity already exist, but double-check)
        if(t.getStatus()==null){
            t.setStatus(com.example.kanban.entity.TaskStatus.TODO);
        }
        if(t.getPriority()==null){
            t.setPriority(com.example.kanban.entity.TaskPriority.MEDIUM);
        }
        // if assignee is set, ensure assignee is member of project (or owner)
        if(t.getAssignee()!=null && t.getAssignee().getId()!=null){
            UUID assigneeId = t.getAssignee().getId();
            boolean isMember = (proj.getOwner()!=null && proj.getOwner().getId().equals(assigneeId)) || proj.getMembers().stream().anyMatch(m->m.getId().equals(assigneeId));
            if(!isMember){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "assignee must be a member of the project");
            }
        }
        return taskRepository.save(t);
    }
    public void delete(UUID id){ taskRepository.deleteById(id); }
}
