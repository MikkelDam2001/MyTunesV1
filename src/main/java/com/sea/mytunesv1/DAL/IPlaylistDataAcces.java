package com.sea.mytunesv1.DAL;

// Project imports
import com.sea.mytunesv1.BE.Playlist;

// Java imports
import java.util.List;

/**
 * Giver adgang til Databasen via PlaylistDAO_DB
 * har mulighed for at hente, lave, redigere og slette playlister i DB.
 * Det er kun PlaylistManager der bruger IPlaylistDataAcces,
 * og kun PlaylistDAO_DB der implementer IPlaylistDataAcces
 * Derfor kan DB skiftes, uden at programmet går i stykker.
 */
public interface IPlaylistDataAcces {
    /**
     * Henter alle playlister fra DB
     * @return En liste med playlister, selv hvis der ikke er nogle playlister (tom liste)
     * @throws Exception Hvis ingen playlister kan hentes, grundet fx. dårlig forbindelse.
     */
    List<Playlist> getAllPlaylists() throws Exception;

    /**
     * Opretter en ny playliste i DB
     * @param newPlaylist med id -1
     * @return en ny tom playliste, der får et id fra DB, da newplaylist altid får id -1.
     * @throws Exception hvis playlisten ikke kunne oprettes, fx hvis der ikke er forbindelse til DB
     */
    Playlist createPlaylist(Playlist newPlaylist) throws Exception;

    /**
     * Redigere i en eksisterende playliste i DB, kun navn kan ændres i GUI.
     * @param playlist skal bruge en playlist med navn, sange, tid og id, DB bruger id til at identifisere playlisten.
     * @throws Exception hvis playlisten ikke kunne redigeres, fx hvis der ikke er forbindelse til DB
     */
    void editPlaylist(Playlist playlist) throws Exception;

    /**
     * Slet en playliste fra DB, derudover sletter den også alle rækker for den valgte playliste, i Playlist_Songs så playlisten bliver tømt lige inden den slettes.
     * @param playlist, med et id til playlisten der er valgt.
     * @throws Exception hvis playlisten ikke kunne slettes, fx hvis der ikke er forbindelse til DB
     */
    void deletePlaylist(Playlist playlist) throws Exception;

   }
