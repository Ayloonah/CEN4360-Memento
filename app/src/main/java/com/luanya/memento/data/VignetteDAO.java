package com.luanya.memento.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.luanya.memento.Vignette;

import java.util.List;

@Dao
public interface VignetteDAO {

    // Add a Vignette
    @Insert
    long insert(Vignette v);

    // Get all vignettes
    @Query("SELECT * FROM vignettes ORDER BY date DESC")
    List<Vignette> getAll();

    // Get a vignette
    @Query("SELECT * FROM vignettes WHERE id = :id")
    Vignette getById(int id);

    // Update a vignette
    @Update
    void update(Vignette v);

    // Delete a vignette
    @Delete
    void delete(Vignette v);
}
