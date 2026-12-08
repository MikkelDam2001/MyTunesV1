package com.sea.mytunesv1.GUI;

// Project imports
import com.sea.mytunesv1.BE.Playlist;
import com.sea.mytunesv1.BE.Song;
import com.sea.mytunesv1.GUI.Model.PlaylistModel;
import com.sea.mytunesv1.GUI.Model.SongModel;

// JavaFX imports
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

// Java imports
import java.io.File;

public class EditController {

    @FXML
    private TextField txtTitle, txtArtist, txtLength, txtFile;
    @FXML
    private ComboBox<String> cmbCategory;
    @FXML
    private TextField txtNameOfNewPlaylist;

    private SongModel songModel;
    private Song selectedSong;
    private File selectedFile;
    private Playlist selectedPlaylist;
    private PlaylistModel playlistModel;

    //songModel er en parameter (som en slags lokal variabel) og this.songModel er en instansvariabel
    public void setSongModel(SongModel songModel) {
        this.songModel = songModel;
    }

    public void setSelectedSong(Song selectedSong) {
        // tager den valgte sang og sætter data ind i edit dialogvinduet så de står der når den åbnes.
        this.selectedSong = selectedSong;
        txtTitle.setText(selectedSong.getTitle());
        txtArtist.setText(selectedSong.getArtist());
        txtFile.setText(selectedSong.getFilepath());

    }

    public void initialize() {
        //tjekker om det dialogvindue der åbnes er af song varianten (har Category) uden dette vil edit playlist crash.
        //hvis Category findes, bliver den fyldt med alle de forskellige kategorier
        if(cmbCategory != null)
            cmbCategory.getItems().addAll("Pop", "Rock", "Hip-Hop", "Jazz", "Classical", "Electronic", "Country", "R&B", "House");
    }

    @FXML
    public void handleSavePlaylistEdit(ActionEvent actionEvent) throws Exception {

        if (selectedPlaylist != null) {
            selectedPlaylist.setName(txtNameOfNewPlaylist.getText());
            playlistModel.editPlaylist(selectedPlaylist);
        }

        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }

    @FXML
    public void handleCancelPlaylistEdit(ActionEvent actionEvent) {
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }

    @FXML
    public void handleCancelEditSong(ActionEvent actionEvent) {
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }

    @FXML
    public void handleSaveSongEdit(ActionEvent actionEvent) throws Exception {

        if (selectedSong != null){
            selectedSong.setTitle(txtTitle.getText());
            selectedSong.setArtist(txtArtist.getText());
            selectedSong.setCategory(cmbCategory.getValue());
            selectedSong.setTime(txtLength.getLength());
            selectedSong.setFilepath(txtFile.getText());
            songModel.editSong(selectedSong);
        }
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();

    }

    public void handleChooseFile(ActionEvent actionEvent) {
        FileChooser chooser = new FileChooser();
        // Adds a file filter in file routing
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("MP3 files", "*.mp3"));
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("WAV files", "*.wav"));
        File file = chooser.showOpenDialog(txtFile.getScene().getWindow());
        if (file != null) {
            // sets file
            selectedFile = file;
            txtFile.setText(file.getName());
        }
    }

    public void setPlaylistModel(PlaylistModel playlistModel) {
        this.playlistModel = playlistModel;
    }

    public void setSelectedPlaylist(Playlist selected) {
        this.selectedPlaylist = selected;
        //setter til at indsætte navnet af den valgte playliste i edit dialog.
        txtNameOfNewPlaylist.setText(selected.getName());
    }
}

