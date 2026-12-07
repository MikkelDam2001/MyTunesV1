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

    public PlaylistModel() throws Exception {
        playlistManager = new PlaylistManager();
        playlistsAvailable = FXCollections.observableArrayList();
        playlistsAvailable.addAll(playlistManager.getAllPlaylists());
        songDAO = new SongDAO_DB();
    }


    public ObservableList<Playlist> getPlaylistsAvailable() {
        return playlistsAvailable;
    }

    public void searchPlaylists(String query) throws Exception {
        List<Playlist> searchResults = playlistManager.searchPlaylists(query);
        playlistsAvailable.clear();
        playlistsAvailable.addAll(searchResults);
    }

    public void createPlaylist(Playlist newPlaylist) throws Exception {
        Playlist createdPlaylist = playlistManager.createPlaylist(newPlaylist);
        playlistsAvailable.add(createdPlaylist);
    }

    public void editPlaylist(Playlist selectedPlaylist) throws Exception {
        //Update playlist in DAL layer (through the layers)
        playlistManager.editPlaylist(selectedPlaylist);
    }

    public void deletePlaylist(Playlist selectedPlaylist) throws Exception {
        //delete Playlist in DAL layer (through the layers)
        playlistManager.deletePlaylist(selectedPlaylist);

        //remove from observable list (and UI)
        playlistsAvailable.remove(selectedPlaylist);
    }

    public int getPlaylistDuration(Playlist playlist) throws Exception {
        return songDAO.getPlaylistDuration(playlist);
    }

    public int getNumberOfSongs(Playlist playlist) throws Exception {
        return playlistManager.getNumberOfSongs(playlist);
    }
}
