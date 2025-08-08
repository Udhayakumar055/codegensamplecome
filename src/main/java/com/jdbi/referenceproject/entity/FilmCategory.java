package com.jdbi.referenceproject.entity;
import lombok.Data;
import java.sql.Timestamp;

public class FilmCategory {
    private int filmId;
    private int categoryId;

	public int getFilmId() {
		return filmId;
	}
	public void setFilmId(int filmId) {
		this.filmId = filmId;
	}
	public int getCategoryId() {
		return categoryId;
	}
	public void setCategoryId(int categoryId) {
		this.categoryId = categoryId;
	}

    
}

