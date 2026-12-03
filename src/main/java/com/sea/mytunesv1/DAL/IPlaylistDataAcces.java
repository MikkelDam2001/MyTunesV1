package com.sea.mytunesv1.DAL;

import com.sea.mytunesv1.BE.Playlist;
import com.sea.mytunesv1.BE.Song;

import java.util.List;

public interface IPlaylistDataAcces {
    List<Playlist> getAllPlaylists() throws Exception;

    Playlist createPlaylist(Playlist newPlaylist) throws Exception;

    void editPlaylist(Playlist playlist) throws Exception;

    void deletePlaylist(Playlist playlist) throws Exception;

   }
