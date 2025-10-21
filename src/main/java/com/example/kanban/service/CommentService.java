package com.example.kanban.service;

import com.example.kanban.entity.Comment;
import com.example.kanban.repository.CommentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    public CommentService(CommentRepository commentRepository){ this.commentRepository = commentRepository; }

    public List<Comment> findAll(){ return commentRepository.findAll(); }
    public List<Comment> findByTaskId(UUID taskId){ return commentRepository.findByTaskId(taskId); }
    public Optional<Comment> findById(UUID id){ return commentRepository.findById(id); }
    public Comment save(Comment c){ return commentRepository.save(c); }
    public void delete(UUID id){ commentRepository.deleteById(id); }
}
