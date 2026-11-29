package com.luanya.memento.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.luanya.memento.Album;
import com.luanya.memento.Vignette;

import java.util.List;

@Dao
public interface AlbumVignetteDAO {

    // Add vignette to an album
    @Query("INSERT OR IGNORE INTO album_vignettes (albumId, vignetteId) VALUES (:albumId, :vignetteId)")
    void addToAlbum(int albumId, int vignetteId);

    // Remove vignette from an album
    @Query("DELETE FROM album_vignettes WHERE albumId = :albumId AND vignetteId = :vignetteId")
    void removeFromAlbum(int albumId, int vignetteId);

    // Get the vignettes in the album
    @Query("SELECT vignettes.* FROM vignettes\n" +
            "INNER JOIN album_vignettes ON vignettes.id = album_vignettes.vignetteId\n" +
            "WHERE album_vignettes.albumId = :albumId\n" +
            "ORDER BY vignettes.date DESC")
    List<Vignette> getVignettesInAlbum(int albumId);

    // Get the albums to which the vignette belongs
    @Query("SELECT albums.* FROM albums\n" +
            "INNER JOIN album_vignettes ON albums.id = album_vignettes.albumId\n" +
            "WHERE album_vignettes.vignetteId = :vignetteId\n" +
            "ORDER BY albums.createdAt DESC")
    List<Album> getAlbumsForVignette(int vignetteId);
}
