package com.luanya.memento;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "albums")
public class Album {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private String createdAt;
    private boolean isFavorite;
    private String color;

    // constructor
    public Album (int id, String name, String createdAt,
                  boolean isFavorite, String color) {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
        this.isFavorite = isFavorite;
        this.color = color;
    }

    // getter methods
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public boolean getIsFavorite() {
        return isFavorite;
    }

    public String getColor() {
        return color;
    }

    // setter methods
    public void setIsFavorite(boolean fave) {
        isFavorite = fave;
    }

    public void setName(String name) {
        this.name = name;
    }
}