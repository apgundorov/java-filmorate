package ru.yandex.practicum.filmorate.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {
    private final Map<Integer, User> users = new LinkedHashMap<>();
    private int nextId = 1;

    @GetMapping
    public synchronized List<User> findAll() {
        return List.copyOf(users.values());
    }

    @PostMapping
    public synchronized User create(@RequestBody User user) {
        validate(user);
        fillDisplayName(user);
        user.setId(nextId++);
        users.put(user.getId(), user);
        log.info("Created user {}", user.getId());
        return user;
    }

    @PutMapping
    public synchronized User update(@RequestBody User user) {
        validate(user);
        if (!users.containsKey(user.getId())) {
            log.warn("User {} not found for update", user.getId());
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        fillDisplayName(user);
        users.put(user.getId(), user);
        log.info("Updated user {}", user.getId());
        return user;
    }

    private void validate(User user) {
        if (user.getEmail() == null || user.getEmail().isBlank() || !user.getEmail().contains("@")) {
            throw invalid("Email must contain @");
        }
        if (user.getLogin() == null || user.getLogin().isBlank()
                || user.getLogin().codePoints().anyMatch(Character::isWhitespace)) {
            throw invalid("Login must not be blank or contain whitespace");
        }
        if (user.getBirthday() == null || user.getBirthday().isAfter(LocalDate.now())) {
            throw invalid("Birthday must be present and must not be in the future");
        }
    }

    private void fillDisplayName(User user) {
        if (user.getName() == null || user.getName().isBlank()) {
            user.setName(user.getLogin());
        }
    }

    private ValidationException invalid(String message) {
        log.warn("User validation failed: {}", message);
        return new ValidationException(message);
    }
}
