package ru.yandex.practicum.filmorate.storage.film;

import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class InMemoryFilmStorage implements FilmStorage {
    private final Map<Integer, Film> films = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public synchronized List<Film> findAll() {
        return List.copyOf(films.values());
    }

    @Override
    public synchronized Film findById(int id) {
        Film film = films.get(id);
        if (film == null) {
            throw new NotFoundException("Film " + id + " not found");
        }
        return film;
    }

    @Override
    public synchronized Film create(Film film) {
        film.setId(nextId++);
        films.put(film.getId(), film);
        return film;
    }

    @Override
    public synchronized Film update(Film film) {
        Film existing = findById(film.getId());
        film.getLikes().addAll(existing.getLikes());
        films.put(film.getId(), film);
        return film;
    }

    @Override
    public synchronized void delete(int id) {
        findById(id);
        films.remove(id);
    }
}
