package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class UserService {
    private final UserStorage userStorage;

    @Autowired
    public UserService(UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    public List<User> findAll() {
        return userStorage.findAll();
    }

    public User findById(int id) {
        return userStorage.findById(id);
    }

    public User create(User user) {
        validate(user);
        fillDisplayName(user);
        User created = userStorage.create(user);
        log.info("Created user {}", created.getId());
        return created;
    }

    public synchronized User update(User user) {
        validate(user);
        fillDisplayName(user);
        User updated = userStorage.update(user);
        log.info("Updated user {}", updated.getId());
        return updated;
    }

    public synchronized void addFriend(int id, int friendId) {
        User user = findById(id);
        User friend = findById(friendId);
        if (id == friendId) {
            throw invalid("A user cannot add themselves as a friend");
        }
        user.getFriends().add(friendId);
        friend.getFriends().add(id);
        log.debug("Added friendship between users {} and {}", id, friendId);
    }

    public synchronized void removeFriend(int id, int friendId) {
        User user = findById(id);
        User friend = findById(friendId);
        user.getFriends().remove(friendId);
        friend.getFriends().remove(id);
        log.debug("Removed friendship between users {} and {}", id, friendId);
    }

    public synchronized List<User> findFriends(int id) {
        return findById(id).getFriends().stream()
                .map(this::findById)
                .toList();
    }

    public synchronized List<User> findCommonFriends(int id, int otherId) {
        User user = findById(id);
        User other = findById(otherId);
        return user.getFriends().stream()
                .filter(other.getFriends()::contains)
                .map(this::findById)
                .toList();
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
