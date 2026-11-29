package com.luanya.memento.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.luanya.memento.Album;
import com.luanya.memento.Vignette;

@Entity(tableName = "album_vignettes",
        primaryKeys = {"albumId", "vignetteId"},
        foreignKeys = {
            @ForeignKey(entity = Album.class,
                    parentColumns = "id",
                    childColumns = "albumId",
                    onDelete =  ForeignKey.CASCADE),
            @ForeignKey(entity = Vignette.class,
                    parentColumns = "id",
                    childColumns = "vignetteId",
                    onDelete =  ForeignKey.CASCADE)},
        indices = {@Index("vignetteId")})
public class AlbumVignette {

    private int albumId;
    private int vignetteId;

    // Constructor
    public AlbumVignette(int albumId, int vignetteId) {
        this.albumId = albumId;
        this.vignetteId = vignetteId;
    }

    // Get the album ID
    public int getAlbumId() {
        return albumId;
    }

    // Get the vignette ID
    public int getVignetteId() {
        return vignetteId;
    }
}
