package com.example.kanban.service;

import com.example.kanban.entity.User;
import com.example.kanban.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    public UserService(UserRepository userRepository){ this.userRepository = userRepository; }

    public List<User> findAll(){ return userRepository.findAll(); }
    public Optional<User> findById(UUID id){ return userRepository.findById(id); }
    public User save(User u){
        // validate unique username and email
        userRepository.findByUsername(u.getUsername()).ifPresent(existing -> {
            if(u.getId()==null || !existing.getId().equals(u.getId())){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "username already in use");
            }
        });
        userRepository.findByEmail(u.getEmail()).ifPresent(existing -> {
            if(u.getId()==null || !existing.getId().equals(u.getId())){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email already in use");
            }
        });
        // password length validation (in case passwordHash is provided directly)
        if(u.getPasswordHash()!=null && u.getPasswordHash().length()<8){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "password must be at least 8 characters");
        }
        return userRepository.save(u);
    }
    public void delete(UUID id){ userRepository.deleteById(id); }
}
