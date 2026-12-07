package com.sea.mytunesv1.DAL.DB;

// Project imports
import com.sea.mytunesv1.BE.Playlist;
import com.sea.mytunesv1.BE.Song;
import com.sea.mytunesv1.DAL.ISongDataAcces;

// Java imports
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SongDAO_DB implements ISongDataAcces {
    DBConnector dbConnector = new DBConnector();

    public SongDAO_DB() throws IOException {
    }

    @Override
    public List<Song> getAllSongs() throws Exception {
        List<Song> songs = new ArrayList<>();

        // get data from db
        // try-with-resources
        try (Connection conn = dbConnector.getConnection();
             Statement stmt = conn.createStatement()) {

            String sql = "SELECT * FROM Song";

            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {

                // transfer rows to arraylist
                int id = rs.getInt("Id");
                String title = rs.getString("Title");
                String artist = rs.getString("Artist");
                String category = rs.getString("Category");
                int time = rs.getInt("Time");
                String filePath = rs.getString("FilePath");


                songs.add(new Song(id, title, artist, category, time, filePath));
            }

        }

        return songs;
    }

    @Override
    public Song createSong(Song newSong) throws Exception {
        String sql = "INSERT INTO Song (Title, Artist, Category, Time, Filepath) VALUES (?,?,?,?,?);";

        try (Connection conn = dbConnector.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            // Bind parameters
            stmt.setString(1, newSong.getTitle());
            stmt.setString(2, newSong.getArtist());
            stmt.setString(3, newSong.getCategory());
            stmt.setInt(4, newSong.getTime());
            stmt.setString(5, newSong.getFilepath());


            // Run the specified SQL statement
            stmt.executeUpdate();

            // Get the generated ID from the DB
            ResultSet rs = stmt.getGeneratedKeys();
            int id = 0;

            if (rs.next()) {
                id = rs.getInt(1);
            }

            // Create song object and send up the layers
            Song createdSong = new Song(id, newSong.getTitle(), newSong.getArtist(), newSong.getCategory(), newSong.getTime(), newSong.getFilepath());

            return createdSong;
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw new Exception("Could not create song", ex);
        }
    }

    @Override
    public void editSong(Song song) throws Exception {
        String sql = "UPDATE Song SET Title = ?, Artist = ?, Category = ?, Time = ?, Filepath = ? WHERE Id = ?";

        // try-with-resources
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // bind parameters til ?
            stmt.setString(1, song.getTitle());
            stmt.setString(2, song.getArtist());
            stmt.setString(3, song.getCategory());
            stmt.setInt(4, song.getTime());
            stmt.setString(5, song.getFilepath());
            stmt.setInt(6, song.getId());


            // run the sql command
            stmt.executeUpdate();
        }

    }

    @Override
    public void deleteSong(Song song) throws Exception {

        String sqlPlaylist = "DELETE FROM Playlist_Songs WHERE Song_Id = ?";
        String sqlSong = "DELETE FROM Song WHERE Id = ?";

        try (Connection conn = dbConnector.getConnection()) {

            // Start transaction
            conn.setAutoCommit(false);

            try {
                // Remove song from all playlists
                try (PreparedStatement stmt = conn.prepareStatement(sqlPlaylist)) {
                    stmt.setInt(1, song.getId());
                    stmt.executeUpdate();
                }

                // Delete song itself
                try (PreparedStatement stmt = conn.prepareStatement(sqlSong)) {
                    stmt.setInt(1, song.getId());
                    stmt.executeUpdate();
                }

                // Save changes
                conn.commit();

            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public List<Song> getSongsOnPlaylist(Playlist playlist) throws Exception {
        List<Song> songsOnPlaylist = new ArrayList<>();
        String sql = "SELECT Song.Time,Song.Title,Song.Artist,Song.Category,Song.FilePath,Song.Id\n" +
                "FROM Song\n" +
                "JOIN Playlist_Songs ON Song.Id= Playlist_Songs.Song_Id\n" +
                "WHERE Playlist_Songs.Playlist_Id = ?\n" +
                "ORDER BY Playlist_Songs.Position";


        // get data from db
        // try-with-resources
        try (Connection conn = dbConnector.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            // bind parameters til ? nummer 1 (det eneste)
            stmt.setInt(1, playlist.getId());

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {

                // transfer rows to arraylist
                int id = rs.getInt("Id");
                String title = rs.getString("Title");
                String artist = rs.getString("Artist");
                String category = rs.getString("Category");
                int time = rs.getInt("Time");
                String filePath = rs.getString("FilePath");


                songsOnPlaylist.add(new Song(id, title, artist, category, time, filePath));
            }

        }

        return songsOnPlaylist;
    }
    @Override
    public void addSongToPlaylist(Song song, Playlist playlist) throws Exception {
        String sql = "INSERT INTO Playlist_Songs (Playlist_Id, Song_Id, Position) "
                + "VALUES (?, ?, (SELECT COALESCE(MAX(Position), -1) + 1 "
                + "FROM Playlist_Songs WHERE Playlist_Id = ?))";

        // try-with-resources
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // bind parameters til ?
            stmt.setInt(1, playlist.getId());
            stmt.setInt(2, song.getId());
            stmt.setInt(3, playlist.getId());

            // run the sql command
            stmt.executeUpdate();
        }
    }

    @Override
    public void removeSongFromPlaylist(Song song, Playlist playlist) throws Exception {
        String sql = "DELETE FROM Playlist_Songs WHERE Playlist_Id = ? AND Song_Id = ?";


        // try-with-resources
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // bind parameters til ?
            stmt.setInt(1, playlist.getId());
            stmt.setInt(2, song.getId());

            // run the sql command
            stmt.executeUpdate();
        }
    }
    public int getPlaylistDuration(Playlist playlist) throws Exception {
        int totalTime = 0;

        List<Song> songs = getSongsOnPlaylist(playlist);

        for (Song song : songs) {
            totalTime += song.getTime();
        }

        return totalTime;
    }

    @Override
    public void swapSongPosition(Playlist playlist, Song a, Song b) throws Exception {
        String sql = "UPDATE Playlist_Songs SET Position = CASE Song_Id "
                + "WHEN ? THEN (SELECT Position FROM Playlist_Songs WHERE Playlist_Id = ? AND Song_Id = ?) "
                + "WHEN ? THEN (SELECT Position FROM Playlist_Songs WHERE Playlist_Id = ? AND Song_Id = ?) "
                + "END "
                + "WHERE Playlist_Id = ? AND Song_Id IN (?, ?) ";

        try
            (Connection conn = dbConnector.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, a.getId());
                stmt.setInt(2, playlist.getId());
                stmt.setInt(3, b.getId());
                stmt.setInt(4, b.getId());
                stmt.setInt(5, playlist.getId());
                stmt.setInt(6, a.getId());
                stmt.setInt(7, playlist.getId());
                stmt.setInt(8, a.getId());
                stmt.setInt(9, b.getId());

                stmt.executeUpdate();

            }
        }

    }

