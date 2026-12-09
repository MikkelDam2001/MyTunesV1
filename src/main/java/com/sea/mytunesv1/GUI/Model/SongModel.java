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

    // Loader alle sange fra DAL laget ind i vores Observable lists, som vises i GUI (tblAllSongs & lstSongsOnPlaylist)
    public SongModel() throws Exception {
        songManager = new SongManager();

        // Opretter en Mp3MetadataReader, som kan læse MP3-filernes længde.
        mp3MetadataReader = new Mp3MetadataReader();

        songsAvailable = FXCollections.observableArrayList();
        songsAvailable.addAll(songManager.getAllSongs());
        songsOnAPlaylist = FXCollections.observableArrayList();
        filteredList = new FilteredList<>(songsAvailable);
    }

    // Opretter en ny sang og tilføjer den til Observable list, så GUI opdateres.
    public void createSong(Song newSong) throws Exception {
        Song createdSong = songManager.createSong(newSong);
        songsAvailable.add(createdSong);
    }
    // Returnerer Observable list af AllSongs, så GUI(MainController) kan vise sangene i tblAllSongs.
    public ObservableList<Song> getSongsAvailable() {
        return songsAvailable;
    }

    // Søger efter sange der matcher titlen og erstatter tableview i tblAllsongs med den søgte sang.
    public void searchSongs(String query) throws Exception {
        List<Song> searchResults = songManager.searchSongs(query);
        songsAvailable.clear();
        songsAvailable.addAll(searchResults);
    }
    // Sletter sang fra DAL laget og fra Observable list, så den fjernes fra GUI.
    public void deleteSong(Song selectedSong) throws Exception {

        // Sletter sang i DAL laget (gennem lagene)
        songManager.deleteSong(selectedSong);

        // Sletter sang fra Observable list(og UI)
        songsAvailable.remove(selectedSong);
    }

    // Gemmer ændringer der laves til en eksisterende sang og vises i GUI.
    public void editSong(Song selectedSong) throws Exception{
        //Update song in DAL layer (through the layers)
        songManager.editSong(selectedSong);
    }

    // Loader sangene på den valgte playlist ind i listen som GUI viser (lstSongsOnPlaylist).
    public void songsOnPlaylist(Playlist playlist) throws Exception{
        List<Song> searchResults = songManager.songsOnPlaylist(playlist);
        songsOnAPlaylist.clear();
        songsOnAPlaylist.addAll(searchResults);
    }

    // Returnerer Observable list af sange på den valgte playlist, så GUi kan vise listen.
    public ObservableList<Song> getSongsOnAPlaylist() {
        return songsOnAPlaylist;
    }

    // Sender MP3-filen videre til Mp3MetadataReader.
    public CompletableFuture<Integer> getSongDuration(File file) {


        // Returnerer sangens længde i sekunder.
        return mp3MetadataReader.getDuration(file);
    }
    // Gemmer sangen på den valgte playlist i DAL laget og tilføjer sangen til listen vist i GUI.
    public void addSongToPlaylist(Song song, Playlist playlist) throws Exception {
        songManager.addSongToPlaylist(song, playlist);
        songsOnAPlaylist.add(song);
    }
    // Fjerner sang på den valgte playlist i DAL laget og fra listen vist i GUI.
    public void removeSongFromPlaylist(Song song, Playlist playlist) throws Exception {
        songManager.removeSongFromPlaylist(song,playlist);

        // Sletter sangen fra playlisten.
        songsOnAPlaylist.remove(song);
    }

    // Formaterer længden af sangen til: timer:minutter:sekunder. (1:09:23) eller minutter:sekunder. (1:23)
    // bruges også til tid på playliste
    public String formatDuration(int time) {

        int hours = time / 3600;
        int minutes = (time % 3600) / 60;
        int seconds = time % 60;

        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        } else {
            return String.format("%d:%02d", minutes, seconds);
        }
    }

    // Giver os mulighed for at flytte sangens position på playlisten.
    public boolean moveSongOnPlaylist(Playlist playlist, int from, int to)throws Exception{
        ObservableList<Song> songs = getSongsOnAPlaylist();

        // Returnerer false hvis positionen er invalid. (samme position eller udenfor listen).
        if (from == to || from < 0 || to < 0 || from >= songs.size() || to >= songs.size()){
            return false;
        }

        // Gemmer den nye rækkefølge i playlisten i DAL laget først.
        songManager.moveSongOnPlaylist(playlist, songs.get(from), songs.get(to));

        // Derefter flyttes sangen på playlisten, så GUI kan vise den nye rækkefølge.
        Song song = songs.remove(from);
        songs.add(to, song);
        return true;
    }

}

