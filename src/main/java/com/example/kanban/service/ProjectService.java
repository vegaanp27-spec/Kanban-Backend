package com.example.kanban.service;

import com.example.kanban.entity.Project;
import com.example.kanban.entity.User;
import com.example.kanban.repository.ProjectRepository;
import com.example.kanban.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository){ this.projectRepository = projectRepository; this.userRepository = userRepository; }

    public List<Project> findAll(){ return projectRepository.findAll(); }

    public List<Project> findAllForUser(UUID userId){
        return projectRepository.findAll().stream()
                .filter(p -> (p.getOwner()!=null && p.getOwner().getId().equals(userId)) || p.getMembers().stream().anyMatch(m->m.getId().equals(userId)))
                .collect(Collectors.toList());
    }

    public Optional<Project> findById(UUID id){ return projectRepository.findById(id); }

    public Optional<Project> findByIdForUser(UUID id, UUID userId){
        Optional<Project> p = projectRepository.findById(id);
        if(p.isEmpty()) return Optional.empty();
        Project proj = p.get();
        boolean isMember = (proj.getOwner()!=null && proj.getOwner().getId().equals(userId)) || proj.getMembers().stream().anyMatch(m->m.getId().equals(userId));
        if(isMember) return Optional.of(proj);
        return Optional.empty();
    }

    public Project save(Project p){
        // validation: dates coherence
        LocalDate s = p.getStartDate();
        LocalDate e = p.getEndDate();
        if(s!=null && e!=null && e.isBefore(s)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "endDate must be equal or after startDate");
        }
        // ensure owner is member
        if(p.getOwner()!=null){
            p.getMembers().add(p.getOwner());
        }
        return projectRepository.save(p);
    }

    public Project save(Project p, UUID currentUserId){
        // if creating and owner not set, set current user as owner
        if(p.getId()==null){
            User owner = userRepository.findById(currentUserId).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current user not found"));
            p.setOwner(owner);
        }
        return save(p);
    }

    public void addMember(UUID projectId, UUID requestorId, UUID memberId){
        Project p = projectRepository.findById(projectId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
        if(p.getOwner()==null || !p.getOwner().getId().equals(requestorId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only project owner can add members");
        }
        User u = userRepository.findById(memberId).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User to add not found"));
        p.getMembers().add(u);
        projectRepository.save(p);
    }

    public void removeMember(UUID projectId, UUID requestorId, UUID memberId){
        Project p = projectRepository.findById(projectId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
        if(p.getOwner()==null || !p.getOwner().getId().equals(requestorId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only project owner can remove members");
        }
        if(p.getOwner()!=null && p.getOwner().getId().equals(memberId)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot remove project owner from members");
        }
        p.getMembers().removeIf(u->u.getId().equals(memberId));
        projectRepository.save(p);
    }

    public void delete(UUID id){ projectRepository.deleteById(id); }
}
