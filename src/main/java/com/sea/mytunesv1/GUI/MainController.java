package com.sea.mytunesv1.GUI;

// Project imports
import com.sea.mytunesv1.BE.Playlist;
import com.sea.mytunesv1.BE.Song;
import com.sea.mytunesv1.GUI.Model.SongModel;
import com.sea.mytunesv1.MyTunesApp;
import com.sea.mytunesv1.GUI.Model.PlaylistModel;

// Java FX imports
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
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
    //Song = hver række indeholder et song objekt... String = kolonner viser tekst..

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

        // Sætter kolonner i tblAllSongs.
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colArtist.setCellValueFactory(new PropertyValueFactory<>("artist"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));

        // GUI tblAllSongs viser minutter og sekunder af sangene i table.
        colTime.setCellValueFactory(cellData ->
                new SimpleStringProperty(songModel.formatDuration(cellData.getValue().getTime())
                )
        );

        //sætter kolonner i tblAllPlaylists.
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
        // Kalder togglePlayPause metode fra musicController.
        musicController.togglePlayPause();
    }

    // button action: åbner newPlaylistDialog
    @FXML
    public void handleNewPlaylist(ActionEvent actionEvent) throws IOException {

    // Loader layoutet af new playlist vinduet fra FXML filen
        FXMLLoader loader = new FXMLLoader(
                MyTunesApp.class.getResource("New/newplaylistdialog.fxml"));
        Parent root = loader.load();

        // Giver PlaylistController adgang til PlaylistModel, så user har mulighed for at gemme en ny playlist.
        PlaylistController playlistController = loader.getController();
        playlistController.setPlaylistModel(playlistModel);

        // sætter stage så dialogpane åbner foran mainview.
        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Add New Playlist");

        // WINDOW_MODAL blokerer mainview indtil dialogpane er lukket igen.
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(
                ((Node)actionEvent.getSource()).getScene().getWindow() );
        stage.show();
    }

    // button action: åbner editPlaylistDialog
    @FXML
    public void handleEditPlaylist(ActionEvent actionEvent) throws IOException {

        // Tjekker om user har valgt en bestemt playliste, som user vil edit.
        Playlist selected = tblPlaylists.getSelectionModel().getSelectedItem();
        if (selected == null) return; // Returnerer ingenting, hvis user ikke har valgt en playlist.

        // Loader layoutet af edit playlist vinduet fra FXML filen.
        FXMLLoader loader = new FXMLLoader(
                MyTunesApp.class.getResource("Edit/editplaylistdialog.fxml"));
        Parent root = loader.load();

        // Giver EditController adgang til PlaylistModel og den valgte playlist, user vil edit.
        EditController editController = loader.getController();
        editController.setPlaylistModel(playlistModel);
        editController.setSelectedPlaylist(selected);

        // sætter stage så dialogpane åbner foran mainview.
        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Edit playlist");

        // WINDOW_MODAL blokerer mainview indtil dialogpane er lukket igen.
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(((Node) actionEvent.getSource()).getScene().getWindow());
        stage.showAndWait();

        // Refresher tblPlaylists så de nye ændringer til playlisten vises.
        tblPlaylists.refresh();

    }

    // button action: åbner deletePlaylistDialog
    @FXML
    public void handleDeletePlaylist(ActionEvent actionEvent) throws IOException {
        // Tjekker om user har valgt en bestemt playliste, som user vil slette.
        Playlist selected = tblPlaylists.getSelectionModel().getSelectedItem();
        if (selected == null) return; // Returnerer ingenting, hvis user ikke har valgt en playlist.

        // Loader layoutet af delete playlist vinduet fra FXML filen.
        FXMLLoader loader = new FXMLLoader(
                MyTunesApp.class.getResource("Delete/deleteplaylistdialog.fxml"));
        Parent root = loader.load();

        // giver DeleteController adgang til PlaylistModel og den valgte playlist, user vil slette.
        DeleteController deleteController = loader.getController();
        deleteController.setPlaylistModel(playlistModel);
        deleteController.setSelectedPlaylist(selected);

        // sætter stage så dialogpane åbner foran mainview.
        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Delete playlist");

        // WINDOW_MODAL blokerer mainview indtil dialogpane er lukket igen.
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(((Node) actionEvent.getSource()).getScene().getWindow());
        stage.showAndWait();

        // Clear playlisten for sange, så playlisten kan slettes.
        if (!playlistModel.getPlaylistsAvailable().contains(selected)) {
            songModel.getSongsOnAPlaylist().clear();
        }

    }

    // Giver user mulighed for at rykke en sang op (-1) eller ned (1) på en playlist.
    private void moveSelectedSong(int step){

        // finder den valgte sangs position og den valgte playlist
        int index = lstSongsOnPlaylist.getSelectionModel().getSelectedIndex();
        Playlist playlist = tblPlaylists.getSelectionModel().getSelectedItem();

        // Tjekker om user har valgt en sang og en playlist
        if (index < 0 || playlist == null)
            return; // returnerer ingenting hvis ingen sang eller playlist er valgt.

        try {
            // Gemmer den nye rækkefølge og opdaterer playlisten
            if (songModel.moveSongOnPlaylist(playlist, index, index + step)) {

                /*
                 Gør at user kan trykke adskillige gange på move knapperne,
                 uden at skulle vælge den samme sang, hvis gang user vil move sangen.
                 */
                lstSongsOnPlaylist.getSelectionModel().select(index + step);
            }
        } catch (Exception err) {
            displayError(err);
        }
    }
    // button action: flytter sangen op på playlisten
    @FXML
    private void handleMoveUp(ActionEvent actionEvent) {
        moveSelectedSong(-1);
    }
    // button action: flytter sangen ned på playlisten
    @FXML
    private void handleMoveDown(ActionEvent actionEvent) {
        moveSelectedSong(1);
    }


    @FXML
    public void handleDeleteSongOnPlaylist(ActionEvent actionEvent) throws IOException {

        // Tjekker om user har valgt en bestemt sang på en playlist, som user vil fjerne.
        Playlist selectedPlaylist = tblPlaylists.getSelectionModel().getSelectedItem();
        Song selectedSong = lstSongsOnPlaylist.getSelectionModel().getSelectedItem();

        // Returnerer ingenting, hvis user ikke har valgt en sang og en playlist.
        if (selectedPlaylist == null||selectedSong == null) return;

        // Loader layoutet af deleteSongOnPlaylist vinduet fra FXML filen.
        FXMLLoader loader = new FXMLLoader(
                MyTunesApp.class.getResource("Delete/deletesongonplaylistdialog.fxml"));
        Parent root = loader.load();

        // Giver DeleteController adgang til SongModel, Playlisten og den valgte som user vil fjerne.
        DeleteController deleteController = loader.getController();
        deleteController.setSongModel(songModel);
        deleteController.setSelectedPlaylist(selectedPlaylist);
        deleteController.setSelectedSong(selectedSong);

        // sætter stage så dialogpane åbner foran mainview.
        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Delete song from playlist");

        // WINDOW_MODAL blokerer mainview, indtil dialogpane er lukket igen.
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(((Node) actionEvent.getSource()).getScene().getWindow());
        stage.showAndWait();

        // Refresher tblPlaylists så de nye ændringer til playlisten vises.
        tblPlaylists.refresh();

    }

    @FXML
    public void handleNewSong(ActionEvent actionEvent) throws IOException {

        // Loader layoutet af newSongDialog vinduet fra FXML filen.
         FXMLLoader loader = new FXMLLoader(
                 MyTunesApp.class.getResource("New/newsongdialog.fxml"));
         Parent root = loader.load();

         // Giver SongController adgang til SongModel, så user kan gemme den nye sang.
         SongController songController = loader.getController();
         songController.setSongModel(songModel);

         // Sætter stage så dialogpane åbner foran mainview.
         Stage stage = new Stage();
         stage.setScene(new Scene(root));
         stage.setTitle("Add new song");

         // WINDOW_MODAL blokerer mainview, indtil dialogpane er lukket igen.
         stage.initModality(Modality.WINDOW_MODAL);
         stage.initOwner(((Node) actionEvent.getSource()).getScene().getWindow());
         stage.showAndWait();

         // Refrsher tblAllSongs, så den nye sang vises på tblAllSongs.
         tblAllSongs.refresh();
    }

    @FXML
    public void handleEditSong(ActionEvent actionEvent) throws IOException {

        // Tjekker om user har valgt en bestemt sang, som user vil edit.
        Song selected = tblAllSongs.getSelectionModel().getSelectedItem();
        if (selected == null) return; // Returnerer ingenting, hvis user ikke har valgt en sang.

        // Loader layoutet af editSongDialog vinduet fra FXML filen.
        FXMLLoader loader = new FXMLLoader(
                MyTunesApp.class.getResource("Edit/editsongdialog.fxml"));
        Parent root = loader.load();

        // Giver EditController adgang til SongModel og den sang user vil edit.
        EditController editController = loader.getController();
        editController.setSongModel(songModel);
        editController.setSelectedSong(selected);

        // Sætter stage, så dialogpane åbner foran mainview
        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Edit song");

        // WINDOW_MODAL blokerer mainview, indtil dialogpane er lukket igen.
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(((Node) actionEvent.getSource()).getScene().getWindow());
        stage.showAndWait();

        // Refresher tblAllSongs så ændringerne vises på tblAllSongs.
        tblAllSongs.refresh();
    }
    @FXML
    public void handleDeleteSong(ActionEvent actionEvent) throws Exception {

        // Tjekker om user har valgt en bestemt sang, som user vil slette.
        Song selected = tblAllSongs.getSelectionModel().getSelectedItem();
        if (selected == null) return; // Returnerer ingenting, hvis user ikke har valgt en sang

        // Loader layoutet af deleteSongDialog vinduet fra FXML filen.
        FXMLLoader loader = new FXMLLoader(
                MyTunesApp.class.getResource("Delete/deletesongdialog.fxml"));
        Parent root = loader.load();

        // Giver DeleteController adgang til SongModel og den sang, som user vil slette.
        DeleteController deleteController = loader.getController();
        deleteController.setSongModel(songModel);
        deleteController.setSelectedSong(selected);

        // sætter stage, så dialogpane åbner foran mainview.
        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Delete Song");

        // WINDOW_MODAL blokerer mainview, indtil dialogpane er lukket igen.
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(((Node) actionEvent.getSource()).getScene().getWindow());
        stage.showAndWait();

        // Refresh tables og lists, så ændringerne vises.
        tblAllSongs.refresh();
        tblPlaylists.refresh();
        lstSongsOnPlaylist.refresh();

        // Finder den playliste brugeren har valgt i tabellen
        Playlist selectedPlaylist = tblPlaylists.getSelectionModel().getSelectedItem();

        // Hvis en playlist er valgt indlæses de sange, som er på playlisten igen, så playlisten er opdateret
        if (selectedPlaylist != null) {
            songModel.songsOnPlaylist(selectedPlaylist);
        }
    }

    // button action: skifter mellem "filter" og "Clear", afhængigt af om user har filtreret eller ej.
    public void handleFilterSongs(ActionEvent actionEvent) throws Exception {
        // button viser teksten "Filter"
        if (btnFilterSongs.getText().equals("Filter")) {

            // Får teksten som user har skrevet.
            String searchText = txtSearchSongs.getText();

            // Viser kun sange der matcher teksten, user har skrevet.
            songModel.searchSongs(searchText);

            // Skifter button til "Clear".
            btnFilterSongs.setText("Clear");
        } else {

            // Clear søgefeltet
            txtSearchSongs.clear();

            // gør at, når user trykker clear, så vises alle sange igen på tblAllSongs.
            String searchText = txtSearchSongs.getText();
            songModel.searchSongs(searchText);

            // Skifter button tilbage til "Filter"
            btnFilterSongs.setText("Filter");
        }
    }
}

