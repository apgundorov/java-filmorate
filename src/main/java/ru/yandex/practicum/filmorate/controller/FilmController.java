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
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/films")
public class FilmController {
    private static final LocalDate EARLIEST_RELEASE_DATE = LocalDate.of(1895, 12, 28);

    private final Map<Integer, Film> films = new LinkedHashMap<>();
    private int nextId = 1;

    @GetMapping
    public synchronized List<Film> findAll() {
        return List.copyOf(films.values());
    }

    @PostMapping
    public synchronized Film create(@RequestBody Film film) {
        validate(film);
        film.setId(nextId++);
        films.put(film.getId(), film);
        log.info("Created film {}", film.getId());
        return film;
    }

    @PutMapping
    public synchronized Film update(@RequestBody Film film) {
        validate(film);
        if (!films.containsKey(film.getId())) {
            log.warn("Film {} not found for update", film.getId());
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Film not found");
        }
        films.put(film.getId(), film);
        log.info("Updated film {}", film.getId());
        return film;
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
