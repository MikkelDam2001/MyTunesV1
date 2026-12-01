package com.sea.mytunesv1.GUI;

// JavaFX imports
import com.sea.mytunesv1.BE.Song;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.Label;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
// Java imports
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class MusicController {


    private MediaPlayer mediaPlayer;
    private List<Song> playlist = new ArrayList<>();
    private int currentIndex = -1;

    private final ReadOnlyObjectWrapper <Song> currentSong = new ReadOnlyObjectWrapper<>();
    private final ReadOnlyBooleanWrapper playing = new ReadOnlyBooleanWrapper(false);


    public ReadOnlyObjectProperty<Song> currentSongProperty() {
        return currentSong.getReadOnlyProperty();
    }

    public ReadOnlyBooleanProperty playingProperty(){
        return playing.getReadOnlyProperty();
    }

    public void setPlaylist (List<Song> songs, int startIndex)
    {
        playlist = new ArrayList<>(songs);
        playAt(startIndex);
    }

    private void playAt(int index) {
        if (index <0 || index >= playlist.size())
            return;
        currentIndex = index;
        Song song = playlist.get(index);

        try {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.dispose();
            }
            URL url = getClass().getResource("/SongFiles/" + song.getFilepath());
            mediaPlayer = new MediaPlayer(new Media(url.toExternalForm()));
            mediaPlayer.statusProperty().addListener((obs, oldS, newS) ->
                    playing.set(newS == MediaPlayer.Status.PLAYING));
            mediaPlayer.setOnEndOfMedia(this::playNext);
            mediaPlayer.play();
            currentSong.set(song);

        } catch (Exception e) {
            e.printStackTrace();
        }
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

    public void playNext(){
        if (playlist.isEmpty())
            return;
        playAt((currentIndex + 1) % playlist.size());
    }

    public void playPrevious(){
        if (playlist.isEmpty())
            return;
        if (mediaPlayer != null && mediaPlayer.getCurrentTime().toSeconds() > 3){
            mediaPlayer.seek(Duration.ZERO);
            return;
        }
        playAt((currentIndex - 1 + playlist.size() % playlist.size()));
    }
}
