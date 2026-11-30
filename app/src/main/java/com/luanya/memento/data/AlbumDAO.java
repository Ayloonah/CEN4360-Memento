package com.luanya.memento.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.luanya.memento.Album;
import com.luanya.memento.Vignette;

import java.util.List;

@Dao
public interface AlbumDAO {

    // Add an album
    @Insert
    long insert(Album a);

    // Get all albums
    @Query("SELECT * FROM albums ORDER BY createdAt DESC")
    List<Album> getAll();

    // Check if album name already used
    @Query("SELECT COUNT(*) FROM albums WHERE name = :name COLLATE NOCASE")
    int countByName(String name);

    // Update an album
    @Update
    void update(Album a);

    // Delete an album
    @Delete
    void delete(Album a);

    // Get an album
    @Query("SELECT * FROM albums WHERE id = :id")
    Album getById(int id);
}
