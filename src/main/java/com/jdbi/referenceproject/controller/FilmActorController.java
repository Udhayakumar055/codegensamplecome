package com.jdbi.referenceproject.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.jdbi.referenceproject.entity.FilmActor;
import com.jdbi.referenceproject.service.FilmActorService;

import java.util.List;

@RestController
@RequestMapping("/film-actors")
public class FilmActorController {

    @Autowired
    private FilmActorService filmActorService;

    @GetMapping("/{actorId}/{filmId}")
    public FilmActor getFilmActor(@PathVariable Long actorId, @PathVariable Long filmId) {
        return filmActorService.getFilmActor(actorId, filmId);
    }

    @GetMapping
    public List<FilmActor> getAllFilmActors() {
        return filmActorService.getAllFilmActors();
    }

    @DeleteMapping("/{actorId}/{filmId}")
    public void deleteFilmActor(@PathVariable Long actorId, @PathVariable Long filmId) {
        filmActorService.deleteFilmActor(actorId, filmId);
    }
}

