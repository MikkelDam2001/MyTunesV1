package com.sea.mytunesv1.GUI;

// Project imports
import com.sea.mytunesv1.BE.Song;
import com.sea.mytunesv1.GUI.Model.SongModel;

// Java FX imports
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

// Java imports
import java.io.File;

public class SongController {

    @FXML
    private TextField txtTitle,txtArtist, txtLength, txtFile;
    @FXML
    private ComboBox<String> cmbCategory;
    @FXML
    private Button btnSaveSongEdit, btnCancelSongEdit;

    private SongModel songModel;

    private File selectedFile;

    private int selectedSongDuration;


    // songModel er en parameter (som en slags lokal variabel) og this.songModel er en instansvariabel
    public void setSongModel(SongModel songModel) {
        this.songModel = songModel;
    }


    //alt hvad der er i initialize bliver kørt når SongController bliver åbnet
    @FXML
    public void initialize(){
        cmbCategory.getItems().addAll("Pop", "Rock", "Hip-Hop", "Jazz", "Classical", "Electronic", "Country", "R&B", "House");
        try {
            this.songModel = new SongModel();
        }catch (Exception e){
            e.printStackTrace();

        }
    }

    // håndtere den valgte fil når man vil oprette en ny sang.
    @FXML
    public void handleChooseFile(ActionEvent actionEvent) {
        //(type, variabel = objekt) bruges til at åbne et nyt vindue hvorfra man vælger en fil
        FileChooser chooser = new FileChooser();
        // filter der gør at man kun kan vælge MP3 eller WAV filer
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("MP3 files", "*.mp3"));
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("WAV files", "*.wav"));
        //åbner vinduet og venter på imput fra bruger
        File file = chooser.showOpenDialog(txtFile.getScene().getWindow());
        if (file != null) {
            // gemmer valgte fil i et felt (selectedFile)
            selectedFile = file;
            txtFile.setText(file.getName());
            // får sangens længde gennem songModel
            songModel.getSongDuration(file).thenAccept(duration -> {

                // får længde, så vi kan bruge det i DB som tal/int...1234
                selectedSongDuration = duration;

                // Viser længden som minutter:sekunder
                int minutes = duration / 60;
                int seconds = duration % 60;

                String formattedDuration = String.format("%d:%02d", minutes, seconds);

                txtLength.setText(formattedDuration);
            });
        }
    }

    //lukker vinduet når cancel trykkes
    @FXML
    private void handleCancelNewSong(ActionEvent actionEvent) {
        ((Stage) ((Node) actionEvent.getSource()).getScene().getWindow()).close();
    }

    @FXML
    private void handleSaveNewSong(ActionEvent actionEvent) {
        // henter det intastede data fra brugeren i UI
        String title = txtTitle.getText();
        String artist = txtArtist.getText();
        String genre = cmbCategory.getValue();
        //hvis ingen genre er valgt, gør ingenting
        if (genre == null){
            return;
        }
        int time = selectedSongDuration;
        String filepath = txtFile.getText();

        //(type variabel = objekt) opretter en ny sang med id = -1 og de data brugeren har valgt
        Song newSong = new Song(-1, title, artist, genre, time, filepath);

        //forsøger at oprette sangen
        try {
            songModel.createSong(newSong);
            Node source = (Node) actionEvent.getSource();
            Stage stage = (Stage) source.getScene().getWindow();
            stage.close();

        // hvis fejl gå i catch og vis bruger en Error
        }catch (Exception err){
            displayError(err);

        }

    }
    //den Error bruger vises
    private void displayError(Throwable t) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Something went wrong");
        alert.setHeaderText(t.getMessage());
        alert.showAndWait();
    }
}
