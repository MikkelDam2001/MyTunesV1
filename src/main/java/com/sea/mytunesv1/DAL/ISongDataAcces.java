package com.sea.mytunesv1.DAL;

// Project imports
import com.sea.mytunesv1.BE.Playlist;
import com.sea.mytunesv1.BE.Song;

// Java imports
import java.util.List;
/**
 * Giver adgang til datakilden via SongDAO_DB
 * har mulighed for at hente, lave, redigere og slette sange i DB.
 * Det er kun SongManager der bruger ISongDataAcces,
 * og kun SongDAO_DB der implementer ISOngDataAcces
 * Derfor kan datakilden skiftes, uden at programmet går i stykker.
 */
public interface ISongDataAcces {
    /**
     * Henter alle sange fra DB
     * @return En liste med sange, selv hvis der ikke er nogle sange (tom liste)
     * @throws Exception Hvis ingen sange kan hentes, grundet fx. dårlig forbindelse.
     */
    List<Song> getAllSongs() throws Exception;

    /**
     * Opretter en ny sang i DB, med flere forskellige felter, den nye sang vil derefter kunne ses i GUI
     * Id vil være -1 fra start men får et nyt af DB
     * @param newSong en ny sang får parameterne, Title, Artist, Category, Length, Filepath og Id.
     * @return En ny sang med de overnævnte parametre og et nyt gyldigt Id.
     * @throws Exception hvis sangen ikke kan oprettes, fx pga. dårlig forbindelse til DB
     */
    Song createSong(Song newSong) throws Exception;

    /**
     * Redigere i en eksisterende sang i DB, alt andet end id kan redigeres i GUI.
     * @param song skal bruge en sang med Title, Artist, Category, Length, Filepath og Id
     * DB bruger id til at identifisere sangen.
     * @throws Exception hvis sangen ikke kunne redigeres, fx hvis der ikke er forbindelse til DB
     */
    void editSong(Song song) throws Exception;

    /**
     * Slet en sang fra DB, inden sangen slettes fra DB, bliver den fjernet fra alle playlister
     * @param song med et gyldigt id, for at den kan identifiseres
     * @throws Exception hvis sangen ikke kunne slettes, fx hvis der ikke er forbindelse til DB
     */
    void deleteSong(Song song) throws Exception;

    /**
     * Henter alle sange på den valgte playliste fra DB
     * @param playlist med et gyldigt id
     * @return en liste med sange der er tilknyttet til playlisten, selv hvis der ikke er nogle (tom liste)
     * @throws Exception hvis listen ikke kunne hentes, fx hvis der ikke er forbindelse til DB
     */
    List<Song> getSongsOnPlaylist(Playlist playlist) throws Exception;

    /**
     * Laver en forbindelse mellem en sang og en playliste i DB,
     * ved at samle song_ID og playlist_ID i en anden tabel med sit eget Id
     * @param song med et gyldigt Id
     * @param playlist med et gyldigt Id
     * @throws Exception hvis listen ikke kunne opdateres, fx hvis der ikke er forbindelse til DB
     */
    void addSongToPlaylist(Song song, Playlist playlist) throws Exception;

    /**
     * Fjerner forbindelsen mellem den valgte sang og playliste
     * sletter rækken med song_Id og playlist_Id i DB der passer med den valgte sang og playliste
     * @param song med et gyldigt Id
     * @param playlist med et gyldigt Id
     * @throws Exception hvis listen ikke kunne opdateres, fx hvis der ikke er forbindelse til DB
     */
    void removeSongFromPlaylist(Song song, Playlist playlist) throws Exception;

    /**
     * Rykker en sang enten op eller ned i en playliste ved at bytte plads med sangen over eller under
     * Den valgte sang (song a) vil fx. rykke op og bytter plads med sangen over den (song b)
     * og gemmer det i position i Playlist_Songs
     * @param playlist med et gyldigt Id
     * @param a er den valgte sang, skal have et gyldigt Id
     * @param b er sangen enten over eller under den valgte, og skal have et gyldigt Id
     * @throws Exception hvis listen ikke kunne opdateres, fx hvis der ikke er forbindelse til DB
     */
    void swapSongPosition(Playlist playlist, Song a, Song b) throws Exception;
}


