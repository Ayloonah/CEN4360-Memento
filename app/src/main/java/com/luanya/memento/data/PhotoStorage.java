package com.luanya.memento.data;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

public class PhotoStorage {

    // Folder inside the app's private storage where picked photos are kept
    private static final String PHOTO_FOLDER = "photos";

    // Copies a picked photo into app storage and returns its file path (null if it fails)
    public static String savePickedPhoto(Context context, Uri uri) {
        File folder = new File(context.getFilesDir(), PHOTO_FOLDER);
        if (!folder.exists() && !folder.mkdirs()) {
            return null;
        }

        // Random name so two photos never overwrite each other
        File photo = new File(folder, UUID.randomUUID() + ".jpg");

        try (InputStream in = context.getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(photo)) {
            if (in == null) {
                return null;
            }

            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }

            return photo.getAbsolutePath();
        } catch (IOException e) {
            // Don't leave a half-copied file behind
            photo.delete();
            return null;
        }
    }
}