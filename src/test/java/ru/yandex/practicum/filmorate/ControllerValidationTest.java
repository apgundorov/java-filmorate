package ru.yandex.practicum.filmorate;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.yandex.practicum.filmorate.controller.FilmController;
import ru.yandex.practicum.filmorate.controller.UserController;
import ru.yandex.practicum.filmorate.exception.ApiExceptionHandler;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.service.FilmService;
import ru.yandex.practicum.filmorate.service.UserService;
import ru.yandex.practicum.filmorate.storage.film.InMemoryFilmStorage;
import ru.yandex.practicum.filmorate.storage.user.InMemoryUserStorage;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ControllerValidationTest {
    @Test
    void filmAcceptsBoundaryValuesAndRejectsAnInvalidUpdate() {
        FilmController controller = filmController();
        Film film = validFilm();
        controller.create(film);

        Film update = validFilm();
        update.setId(film.getId());
        update.setDescription("a".repeat(201));

        assertThrows(ValidationException.class, () -> controller.update(update));
        assertEquals(200, controller.findAll().getFirst().getDescription().length());
    }

    @Test
    void filmRejectsInvalidNameReleaseDateAndDuration() {
        FilmController controller = filmController();
        Film blankName = validFilm();
        blankName.setName(" ");
        Film earlyRelease = validFilm();
        earlyRelease.setReleaseDate(LocalDate.of(1895, 12, 27));
        Film zeroDuration = validFilm();
        zeroDuration.setDuration(0);

        assertThrows(ValidationException.class, () -> controller.create(blankName));
        assertThrows(ValidationException.class, () -> controller.create(earlyRelease));
        assertThrows(ValidationException.class, () -> controller.create(zeroDuration));
    }

    @Test
    void userAcceptsBirthdayTodayAndDefaultsBlankNameToLogin() {
        User user = validUser();
        user.setName(" ");
        assertEquals(user.getLogin(), userController().create(user).getName());
    }

    @Test
    void userRejectsInvalidEmailLoginAndBirthday() {
        UserController controller = userController();
        User invalidEmail = validUser();
        invalidEmail.setEmail("example.com");
        User invalidLogin = validUser();
        invalidLogin.setLogin("bad login");
        User blankLogin = validUser();
        blankLogin.setLogin("");
        User futureBirthday = validUser();
        futureBirthday.setBirthday(LocalDate.now().plusDays(1));

        assertThrows(ValidationException.class, () -> controller.create(invalidEmail));
        assertThrows(ValidationException.class, () -> controller.create(invalidLogin));
        assertThrows(ValidationException.class, () -> controller.create(blankLogin));
        assertThrows(ValidationException.class, () -> controller.create(futureBirthday));
    }

    @Test
    void bothEndpointsRejectEmptyRequestBodies() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(filmController(), userController())
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
        for (String path : new String[]{"/films", "/users"}) {
            mvc.perform(post(path)).andExpect(status().isBadRequest());
            mvc.perform(put(path)).andExpect(status().isBadRequest());
        }
    }

    private FilmController filmController() {
        return new FilmController(new FilmService(new InMemoryFilmStorage(), new InMemoryUserStorage()));
    }

    private UserController userController() {
        return new UserController(new UserService(new InMemoryUserStorage()));
    }

    private Film validFilm() {
        Film film = new Film();
        film.setName("Film");
        film.setDescription("a".repeat(200));
        film.setReleaseDate(LocalDate.of(1895, 12, 28));
        film.setDuration(1);
        return film;
    }

    private User validUser() {
        User user = new User();
        user.setEmail("user@example.com");
        user.setLogin("user");
        user.setBirthday(LocalDate.now());
        return user;
    }
}
