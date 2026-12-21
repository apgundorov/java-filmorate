package ru.yandex.practicum.filmorate.storage.user;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class InMemoryUserStorage implements UserStorage {
    private final Map<Integer, User> users = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public synchronized List<User> findAll() {
        return List.copyOf(users.values());
    }

    @Override
    public synchronized User findById(int id) {
        User user = users.get(id);
        if (user == null) {
            throw new NotFoundException("User " + id + " not found");
        }
        return user;
    }

    @Override
    public synchronized User create(User user) {
        user.setId(nextId++);
        users.put(user.getId(), user);
        return user;
    }

    @Override
    public synchronized User update(User user) {
        User existing = findById(user.getId());
        user.getFriends().addAll(existing.getFriends());
        users.put(user.getId(), user);
        return user;
    }

    @Override
    public synchronized void delete(int id) {
        findById(id);
        users.remove(id);
    }
}
