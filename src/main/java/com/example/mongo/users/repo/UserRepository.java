package com.example.mongo.users.repo;

import com.example.mongo.users.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    List<User> findByNameIgnoreCase(String name);
    List<User> findByAgeGreaterThanEqual(int age);
    Optional<User> findByEmailIgnoreCase(String email);
}
