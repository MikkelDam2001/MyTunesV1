package com.sea.mytunesv1.DAL;

import com.sea.mytunesv1.BE.Playlist;
import com.sea.mytunesv1.BE.Song;

import java.util.List;

public interface ISongDataAcces {
    List<Song> getAllSongs() throws Exception;

    Song createSong(Song newSong) throws Exception;

    void editSong(Song song) throws Exception;

    void deleteSong(Song song) throws Exception;

    List<Song> getSongsOnPlaylist(Playlist playlist) throws Exception;

    void addSongToPlaylist(Song song, Playlist playlist) throws Exception;
}
