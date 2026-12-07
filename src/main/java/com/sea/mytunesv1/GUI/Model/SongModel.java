package com.sea.mytunesv1.GUI.Model;

// Project imports
import com.sea.mytunesv1.BE.Playlist;
import com.sea.mytunesv1.BE.Song;
import com.sea.mytunesv1.BLL.Song.SongManager;
import com.sea.mytunesv1.DAL.Mp3MetadataReader;

// JavaFX imports
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

// Java imports
import java.io.File;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class SongModel {

    private FilteredList <Song> filteredList;

    private ObservableList <Song> songsAvailable;
    private ObservableList <Song> songsOnAPlaylist;

    private SongManager songManager;

    // Opretter en Mp3MetadataReader, som kan læse længden på MP3-filer.
    private Mp3MetadataReader mp3MetadataReader;

    public SongModel() throws Exception {
        songManager = new SongManager();

        // Opretter en Mp3MetadataReader, som kan læse MP3-filernes længde.
        mp3MetadataReader = new Mp3MetadataReader();

        songsAvailable = FXCollections.observableArrayList();
        songsAvailable.addAll(songManager.getAllSongs());
        songsOnAPlaylist = FXCollections.observableArrayList();
        filteredList = new FilteredList<>(songsAvailable);
    }

    public void createSong(Song newSong) throws Exception {
        Song createdSong = songManager.createSong(newSong);
        songsAvailable.add(createdSong);
    }

    public ObservableList<Song> getSongsAvailable() {
        return songsAvailable;
    }

    public void searchSongs(String query) throws Exception {
        List<Song> searchResults = songManager.searchSongs(query);
        songsAvailable.clear();
        songsAvailable.addAll(searchResults);
    }

    public void deleteSong(Song selectedSong) throws Exception {
        //delete song in DAL layer (through the layers)
        songManager.deleteSong(selectedSong);

        //remove from observable list (and UI)
        songsAvailable.remove(selectedSong);
    }

    public void editSong(Song selectedSong) throws Exception{
        //Update song in DAL layer (through the layers)
        songManager.editSong(selectedSong);

        //songsAvailable.update(selectedSong);
    }

    public void songsOnPlaylist(Playlist playlist) throws Exception{
        List<Song> searchResults = songManager.songsOnPlaylist(playlist);
        songsOnAPlaylist.clear();
        songsOnAPlaylist.addAll(searchResults);
    }

    public ObservableList<Song> getSongsOnAPlaylist() {
        return songsOnAPlaylist;
    }

    public CompletableFuture<Integer> getSongDuration(File file) {

        // Sender MP3-filen videre til Mp3MetadataReader.
        // Den returnerer sangens længde i sekunder.
        return mp3MetadataReader.getDuration(file);
    }

    public void addSongToPlaylist(Song song, Playlist playlist) throws Exception {
        songManager.addSongToPlaylist(song, playlist);
        songsOnAPlaylist.add(song);
    }

    public void removeSongFromPlaylist(Song song, Playlist playlist) throws Exception {
        songManager.removeSongFromPlaylist(song,playlist);

        //sletter sangen fra playlisten.
        songsOnAPlaylist.remove(song);
    }

    //Used for showing song length in gui list of all songs
    //used in MainController
    public String formatDuration(int time) {

        int minutes = time / 60;
        int seconds = time % 60;

        return String.format("%d:%02d", minutes, seconds);
    }
    public boolean moveSongOnPlaylist(Playlist playlist, int from, int to)throws Exception{
        ObservableList<Song> songs = getSongsOnAPlaylist();

        if (from == to || from < 0 || to < 0 || from >= songs.size() || to >= songs.size()){
            return false;
        }

        songManager.moveSongOnPlaylist(playlist, songs.get(from), songs.get(to));

        Song song = songs.remove(from);
        songs.add(to, song);
        return true;
    }

}

