package com.jdbi.referenceproject.entity;


import lombok.Data;
import java.sql.Timestamp;

public class FilmActor {
    private int actorId;
    private int filmId;

	public int getActorId() {
		return actorId;
	}
	public void setActorId(int actorId) {
		this.actorId = actorId;
	}
	public int getFilmId() {
		return filmId;
	}
	public void setFilmId(int filmId) {
		this.filmId = filmId;
	}

    
}

