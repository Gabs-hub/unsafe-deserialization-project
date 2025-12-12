package com.gabs.system.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.gabs.system.model.User;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByUsername(String username);
}