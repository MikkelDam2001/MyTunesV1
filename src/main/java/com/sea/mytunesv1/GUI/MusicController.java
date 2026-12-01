package com.sea.mytunesv1.GUI;

// JavaFX imports
import com.sea.mytunesv1.BE.Song;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.scene.control.Label;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
// Java imports
import java.net.URL;

public class MusicController {


    private MediaPlayer mediaPlayer;


    private final ReadOnlyBooleanWrapper playing = new ReadOnlyBooleanWrapper(false);
    public ReadOnlyBooleanProperty playingProperty(){
        return playing.getReadOnlyProperty();
    }

    public void playSong(Song song, Label lblCurrentSong) {
        try {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.dispose();
            }
            URL url = getClass().getResource("/SongFiles/" + song.getFilepath());
            Media media = new Media(url.toExternalForm());

            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.statusProperty().addListener((obs,oldS, newS) ->
                    playing.set(newS == MediaPlayer.Status.PLAYING));
            mediaPlayer.play();
            lblCurrentSong.setText(song.getTitle() + " - " + song.getArtist());
        } catch (Exception e) {
            lblCurrentSong.setText("Could not play: " + song.getTitle());
            e.printStackTrace();
        }
    }
    public void togglePlayPause(){
        if (mediaPlayer == null)
            return;
        if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING){
            mediaPlayer.pause();
        } else {
            mediaPlayer.play();
        }
    }
}
