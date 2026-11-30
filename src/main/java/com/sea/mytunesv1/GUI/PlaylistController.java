package com.sea.mytunesv1.GUI;

// Java FX imports
import com.sea.mytunesv1.BE.Playlist;
import com.sea.mytunesv1.DAL.DB.PlaylistDAO_DB;
import com.sea.mytunesv1.DAL.DB.SongDAO_Mock;
import com.sea.mytunesv1.GUI.Model.PlaylistModel;
import com.sea.mytunesv1.GUI.Model.SongModel;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;



public class PlaylistController {
    @FXML
    private Label lblNewPlaylist, lblPlaylistName;
    @FXML
    private TextField txtNameOfNewPlaylist;
    private PlaylistModel playlistModel;


    public void setPlaylistModel(PlaylistModel playlistModel) {
        this.playlistModel = playlistModel;
    }


    @FXML
    private void handleSaveNewPlaylist(ActionEvent actionEvent) {
        // get user Playlist data from UI
        String name = txtNameOfNewPlaylist.getText();

        Playlist newPlaylist = new Playlist(-1, name, 0, 0);

        try {
            playlistModel.createPlaylist(newPlaylist);
            Node source = (Node) actionEvent.getSource();
            Stage stage = (Stage) source.getScene().getWindow();
            stage.close();


        } catch (Exception err) {
            displayError(err);

        }
    }

    private void displayError(Throwable t)  {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Something went wrong");
        alert.setHeaderText(t.getMessage());
        alert.showAndWait();
    }

    public void handleCancelNewPlaylist(ActionEvent actionEvent) {
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }
}
