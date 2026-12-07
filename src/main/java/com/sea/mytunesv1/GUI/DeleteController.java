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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class DeleteController {
    @FXML
    public Label lblYesNo;
    @FXML
    private Button btnPLDeleteFinal, btnPLCancelFinal, btnSongDeleteFinal, btnSongCancelFinal;

    private SongModel songModel;
    private Song selectedSong;
    private PlaylistModel playlistModel;
    private Playlist selectedPlaylist;

    public void setSongModel(SongModel songModel) {
        this.songModel = songModel;
    }
    public void setSelectedSong(Song selectedSong) {
        this.selectedSong = selectedSong;
    }

    //Her vil vi slette sangen fra allsongs listen.
    @FXML
    public void handleSongDeleteFinal(ActionEvent actionEvent) throws Exception {

        if (selectedSong != null) {
            songModel.deleteSong(selectedSong);
        }
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }

    @FXML
    public void handleSongCancelFinal(ActionEvent actionEvent) {
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }

    @FXML
    public void handleSongOnPLDeleteFinal(ActionEvent actionEvent) throws Exception {
        if (selectedSong != null && selectedPlaylist != null) {
            songModel.removeSongFromPlaylist(selectedSong, selectedPlaylist);
        }
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }

    @FXML
    public void handleSongOnPLCancelFinal(ActionEvent actionEvent) {
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }

    public void setPlaylistModel(PlaylistModel playlistModel) {
        this.playlistModel = playlistModel;
    }

    public void setSelectedPlaylist(Playlist selected) {
        this.selectedPlaylist = selected;
    }

    //Her vil vi slette playlisten fra playlists listen.
    @FXML
    public void handlePLDeleteFinal(ActionEvent actionEvent) throws Exception {

        if (selectedPlaylist != null) {
            playlistModel.deletePlaylist(selectedPlaylist);
        }
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }

    @FXML
    public void handlePLCancelFinal(ActionEvent actionEvent) {
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }
}
