package com.sea.mytunesv1.GUI;

// Project imports
import com.sea.mytunesv1.BE.Playlist;
import com.sea.mytunesv1.BE.Song;
import com.sea.mytunesv1.GUI.Model.PlaylistModel;
import com.sea.mytunesv1.GUI.Model.SongModel;

// Java FX imports
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class DeleteController {
    @FXML
    public Label lblYesNo;

    private SongModel songModel;
    private Song selectedSong;
    private PlaylistModel playlistModel;
    private Playlist selectedPlaylist;

    // songModel er en parameter (som en slags lokal variabel) og this.songModel er en instansvariabel
    public void setSongModel(SongModel songModel) {
        this.songModel = songModel;
    }
    // this.selectedSong er en parameter (som en slags lokal variabel) og selectedSong er en instansvariabel
    public void setSelectedSong(Song selectedSong) {
        this.selectedSong = selectedSong;
    }


    @FXML
    public void handleSongDeleteFinal(ActionEvent actionEvent) throws Exception {
        //Høre til "er du sikker" dialogen for delete song
        //Her vil vi slette sangen fra allsongs listen.
        if (selectedSong != null) {
            songModel.deleteSong(selectedSong);
        }
        //lukker vinduet når cancel trykkes
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }

    @FXML
    public void handleSongCancelFinal(ActionEvent actionEvent) {
        //lukker vinduet når cancel trykkes
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }

    @FXML
    public void handleSongOnPLDeleteFinal(ActionEvent actionEvent) throws Exception {
        //tilhøre "er du sikker" dialogvinduet, og fjerner sangen fra playlisten, hvis der er valgt en sang som er på en playliste.
        if (selectedSong != null && selectedPlaylist != null) {
            songModel.removeSongFromPlaylist(selectedSong, selectedPlaylist);
        }
        //lukker vinduet når cancel trykkes
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }

    @FXML
    public void handleSongOnPLCancelFinal(ActionEvent actionEvent) {
        //lukker vinduet når cancel trykkes
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }

    public void setPlaylistModel(PlaylistModel playlistModel) {
        this.playlistModel = playlistModel;
    }

    public void setSelectedPlaylist(Playlist selected) {
        this.selectedPlaylist = selected;
    }


    @FXML
    public void handlePLDeleteFinal(ActionEvent actionEvent) throws Exception {
        //tilhøre "er du sikker" dialogvinduet, og sletter en playliste hvis der er en valgt
        if (selectedPlaylist != null) {
            playlistModel.deletePlaylist(selectedPlaylist);
        }
        //lukker vinduet når cancel trykkes
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }

    @FXML
    public void handlePLCancelFinal(ActionEvent actionEvent) {
        //lukker vinduet når cancel trykkes
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }
}
