package com.example.mongo.users.api;

import com.example.mongo.users.model.User;
import com.example.mongo.users.repo.UserRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository users;

    public UserController(UserRepository users) {
        this.users = users;
    }

    // GET /api/users?name=alexey&minAge=18
    @GetMapping
    public List<User> findAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer minAge
    ) {
        if (name != null && !name.isBlank()) {
            return users.findByNameIgnoreCase(name);
        }
        if (minAge != null) {
            return users.findByAgeGreaterThanEqual(minAge);
        }
        return users.findAll();
    }

    // GET /api/users/{id}
    @GetMapping("/{id}")
    public User findById(@PathVariable String id) {
        return users.findById(id).orElseThrow(() -> new NotFound("User not found: " + id));
    }

    // POST /api/users
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User create(@Valid @RequestBody User body) {
        body.setId(null); // id генерируется MongoDB
        try {
            return users.save(body);
        } catch (DuplicateKeyException dk) {
            // нарушение уникальности email
            throw new BadRequest("Email already exists");
        }
    }

    // PUT /api/users/{id}
    @PutMapping("/{id}")
    public User update(@PathVariable String id, @Valid @RequestBody User body) {
        User existing = users.findById(id).orElseThrow(() -> new NotFound("User not found: " + id));
        existing.setName(body.getName());
        existing.setEmail(body.getEmail());
        existing.setAge(body.getAge());
        try {
            return users.save(existing);
        } catch (DuplicateKeyException dk) {
            throw new BadRequest("Email already exists");
        }
    }

    // DELETE /api/users/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        if (!users.existsById(id)) throw new NotFound("User not found: " + id);
        users.deleteById(id);
    }

    // Простые исключения для контролируемых ответов
    @ResponseStatus(HttpStatus.NOT_FOUND)
    private static class NotFound extends RuntimeException {
        public NotFound(String msg) { super(msg); }
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    private static class BadRequest extends RuntimeException {
        public BadRequest(String msg) { super(msg); }
    }
}
