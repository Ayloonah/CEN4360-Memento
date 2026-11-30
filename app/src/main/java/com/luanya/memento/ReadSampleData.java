package com.luanya.memento;

import android.content.*;
import android.content.res.*;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.luanya.memento.data.AlbumVignette;

import java.io.*;
import java.util.*;
import org.json.*;

public class ReadSampleData {

    // Read JSON array helper method
    private static JSONArray readJson(Context context, String data) throws IOException, JSONException {
        JSONArray arr;
        StringBuilder sb = new StringBuilder();

        // Grab the assets
        AssetManager am = context.getAssets();

        // Open the JSON, read it
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(am.open("sample_data.json")))) {
            String line;

            while ((line = br.readLine()) != null) {
                sb.append(line);
            }

            // Create the JSON array
            JSONObject json = new JSONObject(sb.toString());
            arr = json.getJSONArray(data);

            return arr;
        }
    }

    // Grabs the sample data from JSON and returns a list with it
    public static List<Vignette> getVignettesData(Context context) {
        List<Vignette> vignettes = new ArrayList<>();

        // Open the JSON, read it
        try {
            JSONArray arr = readJson(context, "vignettes");

            // Build a vignette from each JSON object
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);

                String path = obj.isNull("image_path") ? null
                        : obj.getString("image_path");

                vignettes.add(new Vignette(
                        obj.getInt("vignette_id"),
                        obj.getString("title"),
                        obj.getString("event_time"),
                        obj.getString("location_name"),
                        obj.getString("weather"),
                        obj.getInt("temperature_f"),
                        obj.getString("journal_entry"),
                        obj.getBoolean("is_favorite"),
                        obj.getInt("mood"),
                        path
                ));
            }

            return vignettes;
        } catch (IOException | JSONException e) {
            throw new RuntimeException(e);
        }
    }
    // grabs the sample candidates from JSON and returns a list with them
    public static List<VignetteCandidate> getCandidatesData(Context context) {
        List<VignetteCandidate> candidates = new ArrayList<>();

        try {
            JSONArray arr = readJson(context, "candidates");

            // build a candidate from each JSON object
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);

                candidates.add(new VignetteCandidate(
                        obj.getInt("candidate_id"),
                        obj.getString("location_name"),
                        obj.getString("event_time"),
                        obj.getString("weather"),
                        obj.getInt("temperature_f"),
                        obj.getString("reason")
                ));
            }

            return candidates;
        } catch (IOException | JSONException e) {
            throw new RuntimeException(e);
        }
    }

    // grabs the sample albums from JSON and returns a list with them
    public static List<Album> getAlbumsData(Context context) {
        List<Album> albums = new ArrayList<>();

        try {
            JSONArray arr = readJson(context, "albums");

            // build an album from each JSON object
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);

                albums.add(new Album(
                        obj.getInt("album_id"),
                        obj.getString("name"),
                        obj.getString("created_at"),
                        obj.getBoolean("is_favorite"),
                        obj.getString("color")
                ));
            }

            return albums;
        } catch (IOException | JSONException e) {
            throw new RuntimeException(e);
        }
    }

    // grabs one vignette by its id (null if there isn't one)
    public static Vignette getVignette(Context context, int id) {
        for (Vignette v : getVignettesData(context)) {
            if (v.getId() == id) {
                return v;
            }
        }
        return null;
    }

    // grabs the albums a vignette belongs to
    public static List<Album> getVignetteAlbums(Context context, int vignette) {
        List<Album> vignetteAlbums = new ArrayList<>();
        HashSet<Integer> inAlbums = new HashSet<>();

        try {
            JSONArray arr = readJson(context, "album_vignettes");

            // find the albums this vignette is in and add their id to the set
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                if (obj.getInt("vignette_id") == vignette) {
                    inAlbums.add(obj.getInt("album_id"));
                }
            }

            // add the albums in the set to the list
            for (Album a : getAlbumsData(context)) {
                if (inAlbums.contains(a.getId())) {
                    vignetteAlbums.add(a);
                }
            }

            return vignetteAlbums;
        } catch (IOException | JSONException e) {
            throw new RuntimeException(e);
        }
    }


    // Load an image
    // Load an image (sample photos are asset names, picked photos are file paths)
    public static Bitmap loadImage(Context context, String path) {
        // If no path, return
        if (path == null) {
            return null;
        }

        // Picked photos are full file paths in app storage
        if (path.startsWith("/")) {
            return loadFileImage(path);
        }

        // Open the required image and return it
        AssetManager am = context.getAssets();
        try (InputStream is = am.open(path)) {
            return BitmapFactory.decodeStream(is);
        } catch (IOException e) {
            return null;
        }
    }

    // Load a picked photo, shrunk down so big camera photos don't run out of memory
    private static Bitmap loadFileImage(String path) {
        final int maxSize = 1200;

        // Read just the size first
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, opts);
        if (opts.outWidth <= 0 || opts.outHeight <= 0) {
            return null;
        }

        // Halve it until it's under the max size
        int sample = 1;
        while (opts.outWidth / (sample * 2) >= maxSize || opts.outHeight / (sample * 2) >= maxSize) {
            sample *= 2;
        }

        BitmapFactory.Options decode = new BitmapFactory.Options();
        decode.inSampleSize = sample;
        return BitmapFactory.decodeFile(path, decode);
    }

    // Grab an album's Vignettes
    public static List<Vignette> getAlbumVignettes(Context context, int album) {
        List<Vignette> albumVignettes = new ArrayList<>();
        List<Vignette> vignettes;
        HashSet<Integer> inAlbum = new HashSet<>();

        // Open the JSON, read it
        try {
            JSONArray arr = readJson(context, "album_vignettes");

            // Find the vignettes belonging to this album and add their ID to the set
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                if (obj.getInt("album_id") == album) {
                    inAlbum.add(obj.getInt("vignette_id"));
                }
            }

            // Grab the vignettes
            vignettes = getVignettesData(context);

            // Add the ones in the set to the albumVignettes array
            for (Vignette v : vignettes) {
                if (inAlbum.contains(v.getId())) {
                    albumVignettes.add(v);
                }
            }

            return albumVignettes;
        } catch (IOException | JSONException e) {
            throw new RuntimeException(e);
        }
    }

    // Grab the list of Album/Vignettes pairs
    public static List<AlbumVignette> getAlbumVignettePairs(Context context) {
        List<AlbumVignette> pairs = new ArrayList<>();

        // Open the JSON, read it
        try {
            JSONArray arr = readJson(context, "album_vignettes");

            // Build an AlbumVignette object from each JSON object
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);

                int albumId = obj.getInt("album_id");
                int vignetteId = obj.getInt("vignette_id");
                AlbumVignette av = new AlbumVignette(albumId, vignetteId);

                // Add it to the list
                pairs.add(av);
            }

            return pairs;
        } catch (IOException | JSONException e) {
            throw new RuntimeException(e);
        }
    }
}
