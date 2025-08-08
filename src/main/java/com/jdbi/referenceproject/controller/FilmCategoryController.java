package com.jdbi.referenceproject.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.jdbi.referenceproject.entity.FilmCategory;
import com.jdbi.referenceproject.service.FilmCategoryService;

import java.util.List;

@RestController
@RequestMapping("/film-categories")
public class FilmCategoryController {

    @Autowired
    private FilmCategoryService filmCategoryService;

    @GetMapping("/{filmId}/{categoryId}")
    public FilmCategory getFilmCategory(@PathVariable Long filmId, @PathVariable Long categoryId) {
        return filmCategoryService.getFilmCategory(filmId, categoryId);
    }

    @GetMapping
    public List<FilmCategory> getAllFilmCategories() {
        return filmCategoryService.getAllFilmCategories();
    }

    @DeleteMapping("/{filmId}/{categoryId}")
    public void deleteFilmCategory(@PathVariable Long filmId, @PathVariable Long categoryId) {
        filmCategoryService.deleteFilmCategory(filmId, categoryId);
    }
}

