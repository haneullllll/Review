package com.example.mainactivity.model;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "reviews")
public class ReviewEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String poster;
    public String title;
    public String overview;
    public String releaseDate;
    public float voteAverage;
    public String reviewText;
    public float rating;
    public String watchedDate;

    public ReviewEntity() {}

    public ReviewEntity(String poster, String title,
                        String reviewText, float rating,
                        String watchedDate) {
        this.poster = poster;
        this.title = title;
        this.reviewText = reviewText;
        this.rating = rating;
        this.watchedDate = watchedDate;
    }
}
