package com.sea.mytunesv1.GUI.Model;

// Project imports
import com.sea.mytunesv1.BE.Playlist;
import com.sea.mytunesv1.BE.Song;
import com.sea.mytunesv1.BLL.Playlist.PlaylistManager;

// JavaFX imports
import com.sea.mytunesv1.DAL.DB.PlaylistDAO_DB;
import com.sea.mytunesv1.DAL.DB.SongDAO_DB;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

// Java imports
import java.util.List;

public class PlaylistModel {

    private ObservableList<Playlist> playlistsAvailable;
    private PlaylistManager playlistManager;
    private SongDAO_DB songDAO;

    // Loader alle playlists fra DAL laget ind i vores Observable list som vises i GUI (tblAllPlaylists).
    public PlaylistModel() throws Exception {
        playlistManager = new PlaylistManager();
        playlistsAvailable = FXCollections.observableArrayList();
        playlistsAvailable.addAll(playlistManager.getAllPlaylists());
        songDAO = new SongDAO_DB();
    }

    // Returnerer Observable list af playlists, så GUI(MainController) kan vise playlists.
    public ObservableList<Playlist> getPlaylistsAvailable() {
        return playlistsAvailable;
    }

    // Opretter en ny playlist og tilføjer den til Observable list, så GUI opdateres.
    public void createPlaylist(Playlist newPlaylist) throws Exception {
        Playlist createdPlaylist = playlistManager.createPlaylist(newPlaylist);
        playlistsAvailable.add(createdPlaylist);
    }

    // Gemmer ændringer lavet til en eksisterende playlist og vises i GUI.
    public void editPlaylist(Playlist selectedPlaylist) throws Exception {

        // Opdaterer playlisten i DAL laget (gennem lagene)
        playlistManager.editPlaylist(selectedPlaylist);
    }
    // Sletter playlist fra DAL laget og fra Observable list, så den fjernes fra GUI.
    public void deletePlaylist(Playlist selectedPlaylist) throws Exception {

        // Sletter playlist i DAL laget (gennem lagene)
        playlistManager.deletePlaylist(selectedPlaylist);

        // Sletter den valgte playlist fra observable list(og GUI)
        playlistsAvailable.remove(selectedPlaylist);
    }

    // returnerer total duration af diverse playlist på Observable list i GUI
    public int getPlaylistDuration(Playlist playlist) throws Exception {
        return playlistManager.getPlaylistDuration(playlist);
    }

    // Returnerer Hvor mange sange der er på diverse playlists.
    public int getNumberOfSongs(Playlist playlist) throws Exception {
        return playlistManager.getNumberOfSongs(playlist);
    }
}
