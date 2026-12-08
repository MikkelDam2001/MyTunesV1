package com.sea.mytunesv1.BLL.Song;

// Project imports
import com.sea.mytunesv1.BE.Playlist;
import com.sea.mytunesv1.BE.Song;
import com.sea.mytunesv1.DAL.DB.SongDAO_DB;
import com.sea.mytunesv1.DAL.ISongDataAcces;

// Java imports
import java.io.IOException;
import java.util.List;

public class SongManager {
    private SongSearcher songSearcher = new SongSearcher();
    private ISongDataAcces songDAO;

    //vælger hvorfra vi vil have data. (Database)
    public SongManager() throws IOException {
        songDAO = new SongDAO_DB();
    }

    // Returnerer alle sange fra DAL lag.
    public List<Song> getAllSongs() throws Exception {
        return songDAO.getAllSongs();
    }

    // Gemmer en ny sang, og den nye sang returneres
    public Song createSong(Song newSong) throws Exception {
        return songDAO.createSong(newSong);
    }

    // Returnerer den sang der matcher Sang titlen fra AllSongs.
    public List<Song> searchSongs(String query) throws Exception {
        List<Song> allSongs = getAllSongs();
        List<Song> searchResult = songSearcher.search(allSongs, query);
        return searchResult;
    }

    // Sletter den valgte sang
    public void deleteSong(Song selectedSong) throws Exception {
        songDAO.deleteSong(selectedSong);
    }

    // Opdaterer info på eksisterende sang (titel, artist, kategori osv...)
    public void editSong (Song selectedSong) throws Exception{
        songDAO.editSong(selectedSong);
    }

    // Returnerer sange på den valgte playlist.
    public List<Song> songsOnPlaylist (Playlist playlist) throws Exception {
        return songDAO.getSongsOnPlaylist(playlist);
    }

    // tilføjer sang til den valgte playlist.
    public void addSongToPlaylist (Song song,Playlist playlist) throws Exception {
        songDAO.addSongToPlaylist(song, playlist);
    }

    // fjerner sang fra den valgte playlist.
    public void removeSongFromPlaylist (Song song,Playlist playlist) throws Exception{
        songDAO.removeSongFromPlaylist(song,playlist);
    }

    // returner den nye position for den valgte sang på playlisten.
    public void moveSongOnPlaylist(Playlist playlist, Song a, Song b) throws Exception {
        songDAO.swapSongPosition(playlist, a, b);
    }
}
