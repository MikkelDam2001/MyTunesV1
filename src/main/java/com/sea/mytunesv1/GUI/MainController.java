package com.sea.mytunesv1.GUI;

// Project imports
import com.sea.mytunesv1.BE.Playlist;
import com.sea.mytunesv1.BE.Song;
import com.sea.mytunesv1.GUI.Model.SongModel;
import com.sea.mytunesv1.HelloApplication;
import com.sea.mytunesv1.GUI.Model.PlaylistModel;

// Java FX imports
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.application.Platform;

// Java imports
import java.util.List;
import java.util.Objects;
import java.io.IOException;
import java.util.Locale;


public class MainController {

    @FXML
    public Button btnFilterSongs;
    @FXML
    public TextField txtSearchSongs;
    @FXML
    public Button btnPlayPause;
    @FXML
    private Label lblCurrentSong;
    @FXML
    private Label lblChosenPlaylist;
    @FXML
    private Label lblSongTime;
    @FXML
    private Label lblTotalSongs;
    @FXML
    private TableView<Playlist> tblPlaylists;
    @FXML
    public TableView<Song> tblAllSongs;
    @FXML
    private ListView<Song> lstSongsOnPlaylist;
    @FXML
    private Slider sldSongProgress;

    /* BLIVER MÅSKE BRUGT NÅR VI ADDER METHOD
    @FXML
    private Button btnMoveUp, btnMoveDown, btnDeleteSongOnPlaylist;
     */

    @FXML
    public TableColumn<Song, String> colTitle, colArtist,colCategory, colTime;
    //Song = every row holds a song object.. String = columns show text

    @FXML
    public TableColumn<Playlist, String> colPlName, colPlNumOfSongs,colPlTime;

    private SongModel songModel;
    private MusicController musicController = new MusicController();
    private PlaylistModel playlistModel;
    private final Image playImage = new Image(getClass().getResourceAsStream("/Images/play.png"));
    private final Image pauseImage = new Image(getClass().getResourceAsStream("/Images/pause.png"));
    private final ImageView playPauseView = new ImageView(playImage);

    public MainController(){

        try {
            songModel = new SongModel();
            playlistModel = new PlaylistModel();
        } catch (Exception e) {
            displayError(e);
            e.printStackTrace();
        }
    }

    public void initialize()  {

        // Forbinder tables og lists til de diverse Observable lists i SongModel og PlaylistModel
        tblAllSongs.setItems(songModel.getSongsAvailable());

        tblPlaylists.setItems(playlistModel.getPlaylistsAvailable());

        lstSongsOnPlaylist.setItems(songModel.getSongsOnAPlaylist());

        // Viser hvor mange sange, der er oprettet i tblAllSongs.
        // Holder listen opdateret, når der bliver tilføjet eller slettet en sang.
        lblTotalSongs.textProperty().bind(
                Bindings.size(tblAllSongs.getItems()).asString().concat(" Songs"));

        // Play/Pause ikon registreres.
        playPauseView.setPreserveRatio(true);
        playPauseView.setFitHeight(64);
        btnPlayPause.setGraphic(playPauseView);

        // Viser Pause ikonet når sang afspilles
        // Viser Play ikonet når sang er sat på pause.
        musicController.playingProperty().addListener((obs, wasPlaying, isPlaying) ->
                playPauseView.setImage(isPlaying ? pauseImage : playImage));

        // Viser titel og artist navn, på den valgte sang, under slideren i mainview, Når sangen afspilles.
        musicController.currentSongProperty().addListener((obs, old, song) ->
                lblCurrentSong.setText(song.getTitle() + " - " + song.getArtist()));

        // Regulerer sliderens længde, så den passer til længden af sangen
        musicController.totalSecondsProperty().addListener((obs, oldV, newV) ->
                sldSongProgress.setMax(newV.doubleValue()));

        // Sætter sliderens maximum til længden af sangen.
        musicController.currentSecondsProperty().addListener((obs, oldV, newV) -> {
            if (!sldSongProgress.isValueChanging()) {
                sldSongProgress.setValue(newV.doubleValue());
            }
        });

        /*
        Opdaterer farven på slideren når værdien ændres.
        Opdaterer time label når værdien ændres.
        (Når der bliver skiftet sang).
        */
        sldSongProgress.valueProperty().addListener((obs, oldV, newV) -> {
            updateSliderColor();
            updateTimeLabel();
        });

        /*
        Opdaterer/resetter sliderens farve og time label, når ny sang bliver afspillet.
        (opdateres når sliderens max længde ændres).
         */
        sldSongProgress.maxProperty().addListener((obs, oldV, newV) -> {
            updateSliderColor();
            updateTimeLabel();
        });
        // SLider og time label opdaterer ved afspilning af første sang.
        Platform.runLater(() -> {
            updateSliderColor();
            updateTimeLabel();
        });

        // User kan spole frem og tilbage i den afspillende sang.
        sldSongProgress.valueChangingProperty().addListener((obs, wasChanging, isChanging) -> {
            if (!isChanging) {
                musicController.seek(sldSongProgress.getValue());
            }
        });

        // User kan trykke på slideren track, for at hoppe frem eller tilbage i sangen.
        sldSongProgress.setOnMouseReleased(e -> musicController.seek(sldSongProgress.getValue()));

        // Funktionen dobbelt klik. Når user dobbeltklikker på en sang i tblAllSongs afspilles sangen.
        tblAllSongs.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Song selected = tblAllSongs.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    System.out.println("Selected: ");
                    System.out.println(selected);
                    musicController.setPlaylist(
                            tblAllSongs.getItems(),tblAllSongs.getSelectionModel().getSelectedIndex());
                }
            }

        });
        // Funktionen dobbelt klik. Når user dobbeltklikker på en sang i en playliste (lstSongsOnPlaylist) afspilles sangen.
        lstSongsOnPlaylist.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Song selected = lstSongsOnPlaylist.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    musicController.setPlaylist(
                            lstSongsOnPlaylist.getItems(), lstSongsOnPlaylist.getSelectionModel().getSelectedIndex());
                }
            }
        });

        //listner på playlister, der ændre teksten på label Playlist Navn, og viser den valgte playliste
        tblPlaylists.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {

            // newValue er den playlist, der er valgt, og køre kun så længe en playlist er valgt
            if (newValue != null) {
                lblChosenPlaylist.setText(newValue.getName());

                try {
                    songModel.songsOnPlaylist(newValue);
                }
                catch (Exception e) {
                    displayError(e);
                    e.printStackTrace();
                }
            }

        });

        // Sætter columns i tblAllSongs.
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colArtist.setCellValueFactory(new PropertyValueFactory<>("artist"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));

        // GUI tblAllSongs viser minutter og sekunder af sangene i table.
        colTime.setCellValueFactory(cellData ->
                new SimpleStringProperty(songModel.formatDuration(cellData.getValue().getTime())
                )
        );

        //sætter colums i tblAllPlaylists.
        colPlName.setCellValueFactory(new PropertyValueFactory<>("name"));

        // GUI tblAllPlaylists viser antal sange på de forskellige playlists.
        colPlNumOfSongs.setCellValueFactory(cellData ->
                {
                    try {
                        return new SimpleStringProperty(
                                String.valueOf(
                                        playlistModel.getNumberOfSongs(cellData.getValue())
                                )
                        );
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
        );

        // GUI tblAllSongs viser længden af de forskellige playlists i minutter og sekunder.
        colPlTime.setCellValueFactory(cellData ->
                {
                    try {
                        return new SimpleStringProperty(
                                songModel.formatDuration(
                                        playlistModel.getPlaylistDuration(cellData.getValue())
                                )
                        );
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
        );

        //højreklik menu der skal vise playlister en sang kan tilføjes til.
        ContextMenu songMenu = new ContextMenu();

        //Menu elementer der kan vises ved højreklik
        Menu addToPlaylistMenu = new Menu("Add to Playlist");

        //tilføjer valgte emner til menuen
        songMenu.getItems().add(addToPlaylistMenu);

        //lader tabellen tilgå songMenu
        tblAllSongs.setContextMenu(songMenu);

        //clear addToPlaylist så den bliver fyldt ud hver gang den åbnes.
        songMenu.setOnShowing(event -> {
            addToPlaylistMenu.getItems().clear();
            for (Playlist playlist : playlistModel.getPlaylistsAvailable() ) {
                MenuItem item = new MenuItem(playlist.getName());
                item.setOnAction(e ->{
                        Song selected = tblAllSongs.getSelectionModel().getSelectedItem();
                if (selected == null) return;
                    try {
                        songModel.addSongToPlaylist(selected, playlist);
                        // Update playlist table
                        tblPlaylists.refresh();
                    }
                    catch (Exception ex) {
                        displayError(ex);
                        ex.printStackTrace();
                    }
                });

                addToPlaylistMenu.getItems().add(item);
            }
        });
    }

        private void displayError(Throwable t) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Something went wrong");
            alert.setHeaderText(t.getMessage());
            alert.showAndWait();
        }

        // Formidler længden af en sang til minutter:sekunder (1:23).
        // Vises ved siden af slideren i mainview.
        private String formatTime(double seconds) {
        int total = (int) Math.max(0, seconds);
        return String.format("%d:%02d", total / 60, total % 60);
        }

        // Viser nuværende minut og sekund afspillet af sangen, og længden af sangen ved siden af slideren (1:23 / 3:21).
        private void updateTimeLabel(){
        lblSongTime.setText(formatTime(sldSongProgress.getValue()) + " / " + formatTime(sldSongProgress.getMax()));
        }

        // Opdaterer sliderens farve til grøn ud fra hvor meget af sangen der er blevet afspillet.
        private void updateSliderColor(){
        Node track = sldSongProgress.lookup(".track");
        if (track == null)
            // returnerer ingenting, hvis der ikke er valgt en sang at afspille.
            return;


        double max = sldSongProgress.getMax();
        double pct = max >0 ? sldSongProgress.getValue() / max * 100 : 0;

        // sætter farve på slideren
        track.setStyle(String.format(Locale.US,
                "-fx-background-color: linear-gradient(to right, #1ED760 %.2f%%, #444444 %.2f%%);" +
                         "-fx-background-radius: 5;", pct, pct));
        }

    @FXML
    public void handlePlayNext(ActionEvent actionEvent){
        // Kalder playNext metode fra musicController.
        // Skipper nuværende sang og afspiller næste sang på playlisten.
        musicController.playNext();
    }

    @FXML
    public void handlePlayPrevious(ActionEvent actionEvent){
        // Kalder playPrevious metode fra musicController.
        // Afspiller sangen før den nuværende på playlisten, hvis der er afspillet mindre end 3 sekunder af nuværende sang.
        musicController.playPrevious();
    }
    @FXML
    public void handlePlayPause(ActionEvent actionEvent){
        // Kalder tooglePlayPause metode fra musicController.
        musicController.togglePlayPause();
    }

    @FXML
    public void handleNewPlaylist(ActionEvent actionEvent) throws IOException {

        // SETS NEW PLAYLIST STAGE

        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource("New/newplaylistdialog.fxml"));
        Parent root = loader.load();
        PlaylistController playlistController = loader.getController();
        playlistController.setPlaylistModel(playlistModel);

        // TJEK OP PÅ EVT SPAGHETTI KODE SENERE.
        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Add New Playlist");
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(
                ((Node)actionEvent.getSource()).getScene().getWindow() );
        stage.show();
    }
    @FXML
    public void handleEditPlaylist(ActionEvent actionEvent) throws IOException {
        //getter til valgt playliste
        Playlist selected = tblPlaylists.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        // SETS EDIT PLAYLIST STAGE

        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource("Edit/editplaylistdialog.fxml"));
        Parent root = loader.load();

        EditController editController = loader.getController();
        editController.setPlaylistModel(playlistModel);
        editController.setSelectedPlaylist(selected);

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Edit playlist");
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(((Node) actionEvent.getSource()).getScene().getWindow());
        stage.showAndWait();

        tblPlaylists.refresh();

    }
    @FXML
    public void handleDeletePlaylist(ActionEvent actionEvent) throws IOException {
        // TJEK OP PÅ EVT SPAGHETTI KODE SENERE.
        Playlist selected = tblPlaylists.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        // SETS DELETE PLAYLIST STAGE
        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource("Delete/deleteplaylistdialog.fxml"));
        Parent root = loader.load();

        DeleteController deleteController = loader.getController();
        deleteController.setPlaylistModel(playlistModel);
        deleteController.setSelectedPlaylist(selected);

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Delete playlist");
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(((Node) actionEvent.getSource()).getScene().getWindow());
        stage.showAndWait();

        //clear songsOnAPlaylist så den slettede playlist ikke vises, kun hvis den faktisk slettes.
        if (!playlistModel.getPlaylistsAvailable().contains(selected)) {
            songModel.getSongsOnAPlaylist().clear();
        }


    }

    private void moveSelectedSong(int step){
        int index = lstSongsOnPlaylist.getSelectionModel().getSelectedIndex();
        Playlist playlist = tblPlaylists.getSelectionModel().getSelectedItem();
        if (index < 0 || playlist == null)
            return;

        try {
            if (songModel.moveSongOnPlaylist(playlist, index, index + step)) {
                lstSongsOnPlaylist.getSelectionModel().select(index + step);
            }
        } catch (Exception err) {
            displayError(err);
        }
    }
    @FXML
    private void handleMoveUp(ActionEvent actionEvent) {
        moveSelectedSong(-1);
    }
    @FXML
    private void handleMoveDown(ActionEvent actionEvent) {
        moveSelectedSong(1);
    }
    @FXML
    public void handleDeleteSongOnPlaylist(ActionEvent actionEvent) throws IOException {
        // TJEK OP PÅ EVT SPAGHETTI KODE SENERE.
        Playlist selectedPlaylist = tblPlaylists.getSelectionModel().getSelectedItem();
        Song selectedSong = lstSongsOnPlaylist.getSelectionModel().getSelectedItem();
        if (selectedPlaylist == null||selectedSong == null) return;

        // Sætter delete song on playlist stage
        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource("Delete/deletesongonplaylistdialog.fxml"));
        Parent root = loader.load();

        DeleteController deleteController = loader.getController();
        deleteController.setSongModel(songModel);
        deleteController.setSelectedPlaylist(selectedPlaylist);
        deleteController.setSelectedSong(selectedSong);

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Delete song from playlist");
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(((Node) actionEvent.getSource()).getScene().getWindow());
        stage.showAndWait();

        tblPlaylists.refresh();

    }


    @FXML
    public void handleNewSong(ActionEvent actionEvent) throws IOException {

        // SETS NEW SONG STAGE.
         FXMLLoader loader = new FXMLLoader(
                 HelloApplication.class.getResource("New/newsongdialog.fxml"));
         Parent root = loader.load();

         SongController songController = loader.getController();
         songController.setSongModel(songModel);

         Stage stage = new Stage();
         stage.setScene(new Scene(root));
         stage.setTitle("Add new song");
         stage.initModality(Modality.WINDOW_MODAL);
         stage.initOwner(((Node) actionEvent.getSource()).getScene().getWindow());
         stage.showAndWait();

         tblAllSongs.refresh();
    }

    @FXML
    public void handleEditSong(ActionEvent actionEvent) throws IOException {
        Song selected = tblAllSongs.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        // SETS EDIT SONG STAGE
        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource("Edit/editsongdialog.fxml"));
        Parent root = loader.load();

        EditController editController = loader.getController();
        editController.setSongModel(songModel);
        editController.setSelectedSong(selected);

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Edit song");
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(((Node) actionEvent.getSource()).getScene().getWindow());
        stage.showAndWait();

        tblAllSongs.refresh();
    }
    @FXML
    public void handleDeleteSong(ActionEvent actionEvent) throws Exception {
        Song selected = tblAllSongs.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        // SETS DELETE SONG STAGE
        FXMLLoader loader = new FXMLLoader(
                HelloApplication.class.getResource("Delete/deletesongdialog.fxml"));
        Parent root = loader.load();

        DeleteController deleteController = loader.getController();
        deleteController.setSongModel(songModel);
        deleteController.setSelectedSong(selected);

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Delete Song");
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(((Node) actionEvent.getSource()).getScene().getWindow());
        stage.showAndWait();

        // Refresh tables and lists
        tblAllSongs.refresh();
        tblPlaylists.refresh();
        lstSongsOnPlaylist.refresh();

        //her genindlæser man sangene og opdatere playlistens liste med det samme, så man kan se de opdaterede sange...
        Playlist selectedPlaylist = tblPlaylists.getSelectionModel().getSelectedItem();

        if (selectedPlaylist != null) {
            songModel.songsOnPlaylist(selectedPlaylist);
        }
    }


    public void handleFilterSongs(ActionEvent actionEvent) throws Exception {
        if (btnFilterSongs.getText().equals("Filter")) {

            String searchText = txtSearchSongs.getText();

            songModel.searchSongs(searchText);

            btnFilterSongs.setText("Clear");

        } else {

            txtSearchSongs.clear();

            String searchText = txtSearchSongs.getText();

            songModel.searchSongs(searchText);

            btnFilterSongs.setText("Filter");
        }
    }
}

