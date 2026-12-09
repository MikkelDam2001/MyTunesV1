package com.sea.mytunesv1.GUI;

// Project imports
import com.sea.mytunesv1.BE.Song;

// JavaFX imports
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

// Java imports
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class MusicController {


    private MediaPlayer mediaPlayer;                    // den der faktisk afspiller musik
    private List<Song> playlist = new ArrayList<>();    //liste med en kø af sange
    private int currentIndex = -1;                      //finder hvilken "plads" i køen en sang har (-1=ingenting spiller)

    //værdier som læses direkte fra GUI men kan ikke ændres
    private final ReadOnlyDoubleWrapper currentSeconds = new ReadOnlyDoubleWrapper(0);
    private final ReadOnlyDoubleWrapper totalSeconds = new ReadOnlyDoubleWrapper(0);

    public ReadOnlyDoubleProperty currentSecondsProperty(){
        return currentSeconds.getReadOnlyProperty();
    }

    public ReadOnlyDoubleProperty totalSecondsProperty(){
        return totalSeconds.getReadOnlyProperty();
    }

    //forhindre et crash hvis bruger trækker i slider uden at en sang er valgt.
    public void seek(double seconds){
        if (mediaPlayer != null){
            mediaPlayer.seek(Duration.seconds(seconds));
        }
    }

    //flere værdier der kun kan læses
    private final ReadOnlyObjectWrapper <Song> currentSong = new ReadOnlyObjectWrapper<>();
    private final ReadOnlyBooleanWrapper playing = new ReadOnlyBooleanWrapper(false);


    public ReadOnlyObjectProperty<Song> currentSongProperty() {
        return currentSong.getReadOnlyProperty();
    }

    public ReadOnlyBooleanProperty playingProperty(){
        return playing.getReadOnlyProperty();
    }

    //sætter hvilken sang og hvilken liste der skal afspilles fra, data fåes ved dobbeltklik.
    public void setPlaylist (List<Song> songs, int startIndex)
    {
        playlist = new ArrayList<>(songs);
        playAt(startIndex);
    }

    private void playAt(int index) {
        //hvis ingen sang er valgt gør ingenting (beskyttelse imod at forsøge at afspille noget ugyldigt)
        if (index <0 || index >= playlist.size())
            return;
        //find den valgte sang og gem den i index
        currentIndex = index;
        Song song = playlist.get(index);

        try {
            // hvis mediaPlayer køre, fjern sange der er afspillet så de ikke bruger RAM
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.dispose();
            }
            // Uniform Resource Locator, bruges til at finde filer og deres Filepath
            URL url = getClass().getResource("/SongFiles/" + song.getFilepath());
            //laver en ny afspiller til den nye fil
            MediaPlayer player = new MediaPlayer(new Media(url.toExternalForm()));
            mediaPlayer = player;

            //resetter slider
            currentSeconds.set(0);
            totalSeconds.set(0);

            //får længde af den afspillede fil
            player.setOnReady(() -> totalSeconds.set(player.getTotalDuration().toSeconds()));
            //opdater til den "rigtige tid" følger altså med som tiden går
            player.currentTimeProperty().addListener((obs, oldT, newT) -> currentSeconds.set(newT.toSeconds()));
            //opdatere playing til spiller den eller er den på pause.
            player.statusProperty().addListener((obs, oldS, newS) ->
                    playing.set(newS == MediaPlayer.Status.PLAYING));
            // når sangen er færdig, kald metoden playnext og spil næste sang.
            player.setOnEndOfMedia(this::playNext);
            player.play();
            //opdater GUI så den viser den nye sang
            currentSong.set(song);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void togglePlayPause(){
       //hvis den afspiller så pause, og visa versa
        if (mediaPlayer == null)
            return;
        if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING){
            mediaPlayer.pause();
        } else {
            mediaPlayer.play();
        }
    }

    public void playNext(){
        if (playlist.isEmpty())
            return;
        //afspil den næste i listen, hvis det er den sidste i en playliste starter den forfra
        playAt((currentIndex + 1) % playlist.size());
    }

    public void playPrevious(){
        if (playlist.isEmpty())
            return;
        //hvis man kun er 3 sekunder inde i en sang så bliver dens timer sat til 0 sekunder, ellers afspil forrige sang.
        if (mediaPlayer != null && mediaPlayer.getCurrentTime().toSeconds() > 3){
            mediaPlayer.seek(Duration.ZERO);
            return;
        }
        playAt((currentIndex - 1 + playlist.size()) % playlist.size());
    }
}
