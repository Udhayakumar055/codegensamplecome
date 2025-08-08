package com.jdbi.referenceproject.service;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import org.jdbi.v3.core.Jdbi;
import com.jdbi.referenceproject.dao.ActorDao;
import com.jdbi.referenceproject.dao.CategoryDao;
import com.jdbi.referenceproject.dao.FilmActorDao;
import com.jdbi.referenceproject.dao.FilmCategoryDao;
import com.jdbi.referenceproject.dao.FilmDao;
import com.jdbi.referenceproject.dao.InventoryDao;
import com.jdbi.referenceproject.dao.LanguageDao;
import com.jdbi.referenceproject.dao.StoreDao;
import com.jdbi.referenceproject.entity.Actor;
import com.jdbi.referenceproject.entity.Category;
import com.jdbi.referenceproject.entity.Film;
import com.jdbi.referenceproject.entity.FilmActor;
import com.jdbi.referenceproject.entity.FilmCategory;
import com.jdbi.referenceproject.entity.Inventory;
import com.jdbi.referenceproject.entity.Language;

public class FilmManagementService {
    private final Jdbi jdbi;

    public FilmManagementService(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    // CREATE - Create film with actors and categories
    public int createFilm(Film film, List<Actor> actors, List<Category> categories, Language language) {
        return jdbi.inTransaction(handle -> {
            FilmDao filmDao = handle.attach(FilmDao.class);
            ActorDao actorDao = handle.attach(ActorDao.class);
            FilmActorDao filmActorDao = handle.attach(FilmActorDao.class);
            CategoryDao categoryDao = handle.attach(CategoryDao.class);
            FilmCategoryDao filmCategoryDao = handle.attach(FilmCategoryDao.class);
            LanguageDao languageDao = handle.attach(LanguageDao.class);

            // Create or get language
            int languageId = languageDao.insert(language.getName());
            film.setLanguageId(languageId);

            // Create film
            int filmId = filmDao.insert(film);

            // Create actors and link to film
            for (Actor actor : actors) {
                int actorId = actorDao.insert(actor.getFirstName(), actor.getLastName());
                filmActorDao.insert(actorId, filmId);
            }

            // Create categories and link to film
            for (Category category : categories) {
                int categoryId = categoryDao.insert(category.getName());
                filmCategoryDao.insert(filmId, categoryId);
            }
            
            return filmId;
        });
    }

    // READ - Get film with complete details
    public Map<String, Object> getFilm(int filmId) {
        return jdbi.withHandle(handle -> {
            FilmDao filmDao = handle.attach(FilmDao.class);
            LanguageDao languageDao = handle.attach(LanguageDao.class);
            ActorDao actorDao = handle.attach(ActorDao.class);
            FilmActorDao filmActorDao = handle.attach(FilmActorDao.class);
            CategoryDao categoryDao = handle.attach(CategoryDao.class);
            FilmCategoryDao filmCategoryDao = handle.attach(FilmCategoryDao.class);
            InventoryDao inventoryDao = handle.attach(InventoryDao.class);

            Film film = filmDao.findById(filmId);
            if (film == null) return null;

            Language language = languageDao.findById(film.getLanguageId());
            List<FilmActor> filmActors = filmActorDao.findByFilmId(filmId);
            List<FilmCategory> filmCategories = filmCategoryDao.findByFilmId(filmId);
            List<Inventory> inventory = inventoryDao.findByFilmId(filmId);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("filmId", film.getFilmId());
            result.put("title", film.getTitle());
            result.put("description", film.getDescription());
            result.put("releaseYear", film.getReleaseYear());
            result.put("language", language.getName());
            result.put("rentalDuration", film.getRentalDuration());
            result.put("rentalRate", film.getRentalRate());
            result.put("length", film.getLength());
            result.put("rating", film.getRating());
            result.put("replacementCost", film.getReplacementCost());
            result.put("specialFeatures", film.getSpecialFeatures());

            // Get actors
            List<Map<String, Object>> actorList = filmActors.stream()
                .map(fa -> {
                    Actor actor = actorDao.findById(fa.getActorId());
                    return Map.of(
                        "id", actor.getActorId(),
                        "name", actor.getFirstName() + " " + actor.getLastName()
                    );
                })
                .collect(java.util.stream.Collectors.toList());
            result.put("actors", actorList);

            // Get categories
            List<Map<String, Object>> categoryList = filmCategories.stream()
                .map(fc -> {
                    Category category = categoryDao.findById(fc.getCategoryId());
                    return Map.of(
                        "id", category.getCategoryId(),
                        "name", category.getName()
                    );
                })
                .collect(java.util.stream.Collectors.toList());
            result.put("categories", categoryList);
            
            result.put("totalInventory", inventory.size());

            return (Map<String, Object>) result;
        });
    }

    // READ - Get all films
    public List<Map<String, Object>> getAllFilms() {
        return jdbi.withHandle(handle -> {
            FilmDao filmDao = handle.attach(FilmDao.class);
            return filmDao.findAll().stream()
                .map(film -> getFilm(film.getFilmId()))
                .collect(java.util.stream.Collectors.toList());
        });
    }

    // UPDATE - Update film details
    public void updateFilm(int filmId, Film updatedFilm) {
        jdbi.useTransaction(handle -> {
            FilmDao filmDao = handle.attach(FilmDao.class);
            
            Film existingFilm = filmDao.findById(filmId);
            if (existingFilm == null) {
                throw new IllegalArgumentException("Film not found");
            }
            
            updatedFilm.setFilmId(filmId);
            filmDao.update(updatedFilm);
        });
    }

    // UPDATE - Add actor to film
    public void addActorToFilm(int filmId, int actorId) {
        jdbi.useTransaction(handle -> {
            FilmDao filmDao = handle.attach(FilmDao.class);
            ActorDao actorDao = handle.attach(ActorDao.class);
            FilmActorDao filmActorDao = handle.attach(FilmActorDao.class);
            
            if (filmDao.findById(filmId) == null) {
                throw new IllegalArgumentException("Film not found");
            }
            
            if (actorDao.findById(actorId) == null) {
                throw new IllegalArgumentException("Actor not found");
            }
            
            filmActorDao.insert(actorId, filmId);
        });
    }

    // UPDATE - Add category to film
    public void addCategoryToFilm(int filmId, int categoryId) {
        jdbi.useTransaction(handle -> {
            FilmDao filmDao = handle.attach(FilmDao.class);
            CategoryDao categoryDao = handle.attach(CategoryDao.class);
            FilmCategoryDao filmCategoryDao = handle.attach(FilmCategoryDao.class);
            
            if (filmDao.findById(filmId) == null) {
                throw new IllegalArgumentException("Film not found");
            }
            
            if (categoryDao.findById(categoryId) == null) {
                throw new IllegalArgumentException("Category not found");
            }
            
            filmCategoryDao.insert(filmId, categoryId);
        });
    }

    // DELETE - Remove actor from film
    public void removeActorFromFilm(int filmId, int actorId) {
        jdbi.useTransaction(handle -> {
            FilmActorDao filmActorDao = handle.attach(FilmActorDao.class);
            filmActorDao.delete(actorId, filmId);
        });
    }

    // DELETE - Remove category from film
    public void removeCategoryFromFilm(int filmId, int categoryId) {
        jdbi.useTransaction(handle -> {
            FilmCategoryDao filmCategoryDao = handle.attach(FilmCategoryDao.class);
            filmCategoryDao.delete(filmId, categoryId);
        });
    }

    // DELETE - Delete film and all relationships
    public void deleteFilm(int filmId) {
        jdbi.useTransaction(handle -> {
            FilmDao filmDao = handle.attach(FilmDao.class);
            FilmActorDao filmActorDao = handle.attach(FilmActorDao.class);
            FilmCategoryDao filmCategoryDao = handle.attach(FilmCategoryDao.class);
            InventoryDao inventoryDao = handle.attach(InventoryDao.class);
            
            Film film = filmDao.findById(filmId);
            if (film == null) {
                throw new IllegalArgumentException("Film not found");
            }
            
            // Check for inventory
            List<Inventory> inventory = inventoryDao.findByFilmId(filmId);
            if (!inventory.isEmpty()) {
                throw new IllegalStateException("Cannot delete film with existing inventory");
            }
            
            // Delete film relationships
            List<FilmActor> filmActors = filmActorDao.findByFilmId(filmId);
            for (FilmActor fa : filmActors) {
                filmActorDao.delete(fa.getActorId(), filmId);
            }
            
            List<FilmCategory> filmCategories = filmCategoryDao.findByFilmId(filmId);
            for (FilmCategory fc : filmCategories) {
                filmCategoryDao.delete(filmId, fc.getCategoryId());
            }
            
            // Delete film
            filmDao.deleteById(filmId);
        });
    }

    // CREATE - Add film to store inventory
    public void addFilmToInventory(int filmId, int storeId, int quantity) {
        jdbi.useTransaction(handle -> {
            FilmDao filmDao = handle.attach(FilmDao.class);
            StoreDao storeDao = handle.attach(StoreDao.class);
            InventoryDao inventoryDao = handle.attach(InventoryDao.class);

            if (filmDao.findById(filmId) == null) {
                throw new IllegalArgumentException("Film not found");
            }

            if (storeDao.findById(storeId) == null) {
                throw new IllegalArgumentException("Store not found");
            }

            for (int i = 0; i < quantity; i++) {
                inventoryDao.insert(filmId, storeId);
            }
        });
    }
}