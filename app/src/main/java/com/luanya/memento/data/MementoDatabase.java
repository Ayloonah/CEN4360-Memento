package com.luanya.memento.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.luanya.memento.Album;
import com.luanya.memento.Vignette;

@Database(entities = {Vignette.class, Album.class, AlbumVignette.class}, version = 1)
public abstract class MementoDatabase extends RoomDatabase {
    public abstract AlbumDAO albumDAO();
    public abstract VignetteDAO vignetteDAO();
    public abstract AlbumVignetteDAO albumVignetteDAO();

    // Instance of the db to use throughout the app
    private static MementoDatabase db;

    // Method to get access to that instance
    public static synchronized MementoDatabase getInstance(Context context) {
        if (db == null) {
            db = Room.databaseBuilder(context.getApplicationContext(),
                            MementoDatabase.class, "MementoDatabase")
                    .allowMainThreadQueries().fallbackToDestructiveMigration(true)
                    .build();
        }
        return db;
    }
}
