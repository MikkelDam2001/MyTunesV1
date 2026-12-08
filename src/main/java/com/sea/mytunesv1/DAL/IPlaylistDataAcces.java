package com.sea.mytunesv1.DAL;

// Project imports
import com.sea.mytunesv1.BE.Playlist;

// Java imports
import java.util.List;

/**
 * Giver adgang til datakilden via PlaylistDAO_DB
 * har mulighed for at hente, lave, redigere og slette playlister i datakilden.
 * Det er kun PlaylistManager der bruger IPlaylistDataAcces,
 * og kun PlaylistDAO_DB der implementer IPlaylistDataAcces
 * Derfor kan datakilden skiftes, uden af programmet går i stykker.
 */
public interface IPlaylistDataAcces {
    /**
     * Henter alle playlister fra datakilden
     * @return En liste med playlister, selv hvis der ikke er nogle playlister (tom liste)
     * @throws Exception Hvis ingen playlister kan hentes, grundet fx. dårlig forbindelse.
     */
    List<Playlist> getAllPlaylists() throws Exception;

    /**
     *Opretter en ny playliste i datakilden
     * @param newPlaylist
     * @return en ny tom playliste
     * @throws Exception hvis playlisten ikke kunne oprettes, fx hvis der ikke er forbindelse til DB
     */
    Playlist createPlaylist(Playlist newPlaylist) throws Exception;

    /**
     * Redigere i en eksisterende playliste i datakilden, kun navn kan ændres.
     * @param playlist
     * @throws Exception hvis playlisten ikke kunne redigeres, fx hvis der ikke er forbindelse til DB
     */
    void editPlaylist(Playlist playlist) throws Exception;

    /**
     * Slet en playliste fra datakilden
     * @param playlist
     * @throws Exception hvis playlisten ikke kunne slettes, fx hvis der ikke er forbindelse til DB
     */
    void deletePlaylist(Playlist playlist) throws Exception;

   }
