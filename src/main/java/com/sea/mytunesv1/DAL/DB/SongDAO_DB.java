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

        // få data fra database
        // try-with-resources
        try (Connection conn = dbConnector.getConnection();
             Statement stmt = conn.createStatement()) {

            String sql = "SELECT * FROM Song";

            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {

                // hent data fra rækker over i song variabler og dermed har det til listen af sange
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

            // Binder parametre
            stmt.setString(1, newSong.getTitle());
            stmt.setString(2, newSong.getArtist());
            stmt.setString(3, newSong.getCategory());
            stmt.setInt(4, newSong.getTime());
            stmt.setString(5, newSong.getFilepath());


            // kør sql forespørgsel
            stmt.executeUpdate();

            // få det automatisk generede id fra databasen
            ResultSet rs = stmt.getGeneratedKeys();
            int id = 0;

            if (rs.next()) {
                id = rs.getInt(1);
            }

            //her laves sangen med tilsvarende værdier
            Song createdSong = new Song(id, newSong.getTitle(), newSong.getArtist(), newSong.getCategory(), newSong.getTime(), newSong.getFilepath());

            return createdSong;
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw new Exception("Could not create song", ex);
        }
    }

    //finder det generede id til en sang og opdatere værdierne af data...title, artist...
    @Override
    public void editSong(Song song) throws Exception {
        String sql = "UPDATE Song SET Title = ?, Artist = ?, Category = ?, Time = ?, Filepath = ? WHERE Id = ?";

        // try-with-resources
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // binder parametre til ?
            stmt.setString(1, song.getTitle());
            stmt.setString(2, song.getArtist());
            stmt.setString(3, song.getCategory());
            stmt.setInt(4, song.getTime());
            stmt.setString(5, song.getFilepath());
            stmt.setInt(6, song.getId());


            // kør sql forespørgsel
            stmt.executeUpdate();
        }

    }

    @Override
    public void deleteSong(Song song) throws Exception {

        String sqlPlaylist = "DELETE FROM Playlist_Songs WHERE Song_Id = ?";
        String sqlSong = "DELETE FROM Song WHERE Id = ?";

        try (Connection conn = dbConnector.getConnection()) {

            // autocommit er som standard true, hvilket gør at enhver sql forespørgsel bliver gemt(committed) når den er udført.
            // bruger autocommit = false, fordi man på den måde sikre sig at både slet fra playlister og slet sangen bliver opfyldt inden man gemmer ændringerne
            conn.setAutoCommit(false);

            try {
                // slet fra alle playlister
                try (PreparedStatement stmt = conn.prepareStatement(sqlPlaylist)) {
                    stmt.setInt(1, song.getId());
                    stmt.executeUpdate();
                }

                // slet selve sangen
                try (PreparedStatement stmt = conn.prepareStatement(sqlSong)) {
                    stmt.setInt(1, song.getId());
                    stmt.executeUpdate();
                }

                // her gemmer man ændringerne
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


        // få data fra databasen
        // try-with-resources
        try (Connection conn = dbConnector.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            // binder parametre til ? nummer 1 (det eneste)
            stmt.setInt(1, playlist.getId());

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {

                //henter parameter data fra given sang fra databasen og indsætter det i arraylisten af sange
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


    //sql lavet, for at tilføje sangen nederst på listen.
    @Override
    public void addSongToPlaylist(Song song, Playlist playlist) throws Exception {
        String sql = "INSERT INTO Playlist_Songs (Playlist_Id, Song_Id, Position) "
                + "VALUES (?, ?, (SELECT COALESCE(MAX(Position), -1) + 1 "
                + "FROM Playlist_Songs WHERE Playlist_Id = ?))";

        // try-with-resources
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // binder parametre til ?
            stmt.setInt(1, playlist.getId());
            stmt.setInt(2, song.getId());
            stmt.setInt(3, playlist.getId());

            // kør sql forespørgsel
            stmt.executeUpdate();
        }
    }

    //finder playlist id og song id...
    @Override
    public void removeSongFromPlaylist(Song song, Playlist playlist) throws Exception {
        String sql = "DELETE FROM Playlist_Songs WHERE Playlist_Id = ? AND Song_Id = ?";


        // try-with-resources
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // binder parametre til ?
            stmt.setInt(1, playlist.getId());
            stmt.setInt(2, song.getId());

            // kør sql forespørgsel
            stmt.executeUpdate();
        }
    }


    public int getPlaylistDuration(Playlist playlist) throws Exception {
        int totalTime = 0;

        //laver en liste med alle sange fra en playliste
        List<Song> songs = getSongsOnPlaylist(playlist);

        //kører alle sange igennem og tilføjer deres tid (int / sekunder)
        for (Song song : songs) {
            totalTime += song.getTime();
        }

        //totalTime = en int / sekunder
        return totalTime;
    }


    //finder positionen af de 2 sange, som skal byttes rundt.. ryk op eller ned...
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

