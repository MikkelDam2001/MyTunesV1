package com.sea.mytunesv1.DAL;

// Project imports
import com.sea.mytunesv1.BE.Playlist;

// Java imports
import java.util.List;

public interface IPlaylistDataAcces {
    List<Playlist> getAllPlaylists() throws Exception;

    Playlist createPlaylist(Playlist newPlaylist) throws Exception;

    void editPlaylist(Playlist playlist) throws Exception;

    void deletePlaylist(Playlist playlist) throws Exception;

   }
