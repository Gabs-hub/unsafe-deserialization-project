package com.gabs.system.service;

import org.springframework.stereotype.Service;

import com.gabs.system.dto.UserRequest;
import com.gabs.system.model.SessionUser;
import com.gabs.system.model.User;
import com.gabs.system.repository.UserRepository;

import java.io.*;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public List<User> findAll() {
        return repository.findAll();
    }

    public Optional<User> findByUsername(String username) {
        return repository.findByUsername(username);
    }

    public Optional<User> findById(String id) {
        return repository.findById(id);
    }

    public User create(UserRequest dto) {

        if (repository.findByUsername(dto.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        User u = new User();
        u.setUsername(dto.getUsername());
        u.setPassword(dto.getPassword());
        u.setRole(dto.getRole());
        return repository.save(u);
    }

    public User update(String id, UserRequest dto) {

        Optional<User> existingUser = repository.findByUsername(dto.getUsername());
        if (existingUser.isPresent() && !existingUser.get().getId().equals(id)) {
            throw new RuntimeException("Username already exists");
        }
        return repository.findById(id)
                .map(existing -> {
                    existing.setUsername(dto.getUsername());
                    existing.setPassword(dto.getPassword());
                    existing.setRole(dto.getRole());
                    return repository.save(existing);
                })
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public void delete(String id) {
        repository.deleteById(id);
    }

    public byte[] serialize(Object obj) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
            return baos.toByteArray();
        }
    }

    public SessionUser deserialize(byte[] data) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
             ObjectInputStream ois = new ObjectInputStream(bais)) {

            Object obj = ois.readObject();
            if (!(obj instanceof SessionUser)) {
                throw new IOException("Unexpected class: " + obj.getClass().getName());
            }
            return (SessionUser) obj;
        }
    }
}
