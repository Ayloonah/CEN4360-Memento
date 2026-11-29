package com.luanya.memento.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteConstraintException;
import android.util.Log;

import com.luanya.memento.Album;
import com.luanya.memento.ReadSampleData;
import com.luanya.memento.Vignette;

import java.util.List;

public class SampleDataLoader {

    // Loads in the sample data into the database on first app launch
    public static void loadIfNeeded(Context context) {

        // Load the user's shared preferences
        SharedPreferences prefs = context.getSharedPreferences("memento_prefs", Context.MODE_PRIVATE);

        // See if sample data is already in db
        boolean isInDb = prefs.getBoolean("sample_data_stored", false);

        // If sample data wasn't loaded, load it
        if (!isInDb) {
            try {
                MementoDatabase db = MementoDatabase.getInstance(context);

                db.runInTransaction(() -> {
                    // Grab the sample vignettes and add them to db
                    List<Vignette> vignettes = ReadSampleData.getVignettesData(context);
                    for (Vignette v : vignettes) {
                        long id = db.vignetteDAO().insert(v);
                        Log.i("Memento-db", "Sample vignette " + id + " added to db.");
                    }

                    // Grab the sample albums and add them to db
                    List<Album> albums = ReadSampleData.getAlbumsData(context);
                    for (Album a : albums) {
                        long id = db.albumDAO().insert(a);
                        Log.i("Memento-db", "Sample album " + id + " added to db.");
                    }

                    // Connect related albums and vignettes
                    List<AlbumVignette> albumVignettes = ReadSampleData.getAlbumVignettePairs(context);
                    for (AlbumVignette av : albumVignettes) {
                        db.albumVignetteDAO().addToAlbum(av.getAlbumId(), av.getVignetteId());
                    }
                });

                // Update Shared Preferences
                prefs.edit().putBoolean("sample_data_stored", true).apply();
            } catch (RuntimeException e) {
                Log.e("Memento-db", "Sample data wasn't loaded.", e);
            }
        }
    }
}
