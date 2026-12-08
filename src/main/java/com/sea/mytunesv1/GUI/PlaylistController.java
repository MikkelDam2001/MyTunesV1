package com.sea.mytunesv1.GUI;

// Project imports
import com.sea.mytunesv1.BE.Playlist;
import com.sea.mytunesv1.BE.Song;
import com.sea.mytunesv1.GUI.Model.PlaylistModel;

// Java FX imports
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.List;


public class PlaylistController {
    @FXML
    private TextField txtNameOfNewPlaylist;
    private PlaylistModel playlistModel;


    // playlistModel er en parameter (som en slags lokal variabel) og this.playlistModel er en instansvariabel
    public void setPlaylistModel(PlaylistModel playlistModel) {
        this.playlistModel = playlistModel;
    }


    @FXML
    private void handleSaveNewPlaylist(ActionEvent actionEvent) {
        // får data fra Bruger i UI (navn til ny playliste)
        String name = txtNameOfNewPlaylist.getText();

        Playlist newPlaylist = new Playlist(-1, name, 0, 0);

        //forsøger at oprette en ny playliste
        try {
            playlistModel.createPlaylist(newPlaylist);
            Node source = (Node) actionEvent.getSource();
            Stage stage = (Stage) source.getScene().getWindow();
            stage.close();

        // hvis fejl gå i catch og vis bruger en Error
        } catch (Exception err) {
            displayError(err);

        }
    }
    //den Error bruger vises
    private void displayError(Throwable t)  {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Something went wrong");
        alert.setHeaderText(t.getMessage());
        alert.showAndWait();
    }

    //lukker vinduet hvis cancel trykkes
    public void handleCancelNewPlaylist(ActionEvent actionEvent) {
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }
}
