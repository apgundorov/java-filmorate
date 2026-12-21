package ru.yandex.practicum.filmorate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.film.FilmStorage;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
public class FilmService {
    private static final LocalDate EARLIEST_RELEASE_DATE = LocalDate.of(1895, 12, 28);

    private final FilmStorage filmStorage;
    private final UserStorage userStorage;

    @Autowired
    public FilmService(FilmStorage filmStorage, UserStorage userStorage) {
        this.filmStorage = filmStorage;
        this.userStorage = userStorage;
    }

    public List<Film> findAll() {
        return filmStorage.findAll();
    }

    public Film findById(int id) {
        return filmStorage.findById(id);
    }

    public Film create(Film film) {
        validate(film);
        Film created = filmStorage.create(film);
        log.info("Created film {}", created.getId());
        return created;
    }

    public synchronized Film update(Film film) {
        validate(film);
        Film updated = filmStorage.update(film);
        log.info("Updated film {}", updated.getId());
        return updated;
    }

    public synchronized void addLike(int id, int userId) {
        Film film = findById(id);
        userStorage.findById(userId);
        film.getLikes().add(userId);
        log.debug("Added like by user {} to film {}", userId, id);
    }

    public synchronized void removeLike(int id, int userId) {
        Film film = findById(id);
        userStorage.findById(userId);
        film.getLikes().remove(userId);
        log.debug("Removed like by user {} from film {}", userId, id);
    }

    public synchronized List<Film> findPopular(int count) {
        if (count < 0) {
            throw invalid("Count must not be negative");
        }
        return findAll().stream()
                .sorted(Comparator.comparingInt((Film film) -> film.getLikes().size()).reversed())
                .limit(count)
                .toList();
    }

    private void validate(Film film) {
        if (film.getName() == null || film.getName().isBlank()) {
            throw invalid("Film name must not be blank");
        }
        if (film.getDescription() != null && film.getDescription().length() > 200) {
            throw invalid("Film description must have at most 200 characters");
        }
        if (film.getReleaseDate() == null || film.getReleaseDate().isBefore(EARLIEST_RELEASE_DATE)) {
            throw invalid("Film release date must be on or after 1895-12-28");
        }
        if (film.getDuration() <= 0) {
            throw invalid("Film duration must be positive");
        }
    }

    private ValidationException invalid(String message) {
        log.warn("Film validation failed: {}", message);
        return new ValidationException(message);
    }
}
