package com.sea.mytunesv1.DAL.DB;

//project imports
import com.sea.mytunesv1.BE.Playlist;
import com.sea.mytunesv1.DAL.IPlaylistDataAcces;

//java imports
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlaylistDAO_DB implements IPlaylistDataAcces {

    DBConnector dbConnector = new DBConnector();

    public PlaylistDAO_DB() throws IOException{

    }


    //henter alle playlists fra databasen gennem en sql forespørgsel og henter dataene.
    @Override
    public List<Playlist> getAllPlaylists() throws Exception {
        List<Playlist> playlists = new ArrayList<>();

        // få data fra db
        // try-with-resources
        try (Connection conn = dbConnector.getConnection();
             Statement stmt = conn.createStatement()) {

            String sql = "SELECT * FROM Playlist";

            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {

                // transfer rows to arraylist
                int id = rs.getInt("Id");
                String name = rs.getString("Name");
                int songs = rs.getInt("Songs");
                int time = rs.getInt("Time");

                playlists.add(new Playlist(id, name, songs, time));
            }

        }

        return playlists;
    }

    //Her oprettes forbindelse til databasen og laver en sql forespørgsel, hvor man opretter en ny playliste.
    @Override
    public Playlist createPlaylist(Playlist newPlaylist) throws Exception {
        String sql = "INSERT INTO Playlist (Name, Songs, Time) VALUES (?,0,0);";

        try (Connection conn = dbConnector.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            // Binder parametre
            stmt.setString(1,newPlaylist.getName());

            // kører sql forespørgslen
            stmt.executeUpdate();

            // får det automatisk genererede id fra databasen
            ResultSet rs = stmt.getGeneratedKeys();
            int id = 0;

            if (rs.next()) {
                id = rs.getInt(1);
            }

            // laver playlist objekt og sender den igennem 3-lags
            Playlist createdPlaylist = new Playlist(id, newPlaylist.getName(),0,0);

            return createdPlaylist;
        }
        catch (SQLException ex)
        {
            ex.printStackTrace();
            throw new Exception("Could not create playlist", ex);
        }
    }


    //opretter forbindelse til database, spørgsmålstegn får følgende data.
    @Override
    public void editPlaylist(Playlist playlist) throws Exception {
        String sql = "UPDATE Playlist SET Name = ?, Songs = ?, Time = ? WHERE Id = ?";

        // try-with-resources
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)){

            // binder parametre til ?
            stmt.setString(1, playlist.getName());
            stmt.setInt(2, playlist.getSongs());
            stmt.setInt(3, playlist.getTime());
            stmt.setInt(4, playlist.getId());


            // kører sql forespørgsel
            stmt.executeUpdate();

    }



    }



    @Override
    public void deletePlaylist(Playlist playlist) throws Exception {
        String sqlSong = "DELETE FROM Playlist_Songs WHERE Playlist_Id = ?";
        String sqlPlaylist = "DELETE FROM Playlist WHERE Id = ?";

        // try-with-resources
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement stmtSongs = conn.prepareStatement(sqlSong);
            PreparedStatement stmtPlaylists = conn.prepareStatement(sqlPlaylist)){

            // binder parametre til ? for sange på playlisten
            stmtSongs.setInt(1, playlist.getId());

            // kør sql forespørgsel
            stmtSongs.executeUpdate();

            // binder parametre til ? for playlisten
            stmtPlaylists.setInt(1, playlist.getId());

            // kør sql forespørgsel
            stmtPlaylists.executeUpdate();

        }
    }



}


