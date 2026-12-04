package com.sea.mytunesv1.DAL;

// JavaFX imports
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

// Java imports
import java.io.File;
import java.util.concurrent.CompletableFuture;


public class Mp3MetadataReader {

    // Finder længden på en MP3-fil og returnerer den i sekunder.
    // CompletableFuture bruges, fordi indlæsningen sker asynkront.
    public CompletableFuture<Integer> getDuration(File file) {

        // Opretter et CompletableFuture, som senere skal indeholde sangens længde.
        CompletableFuture<Integer> future = new CompletableFuture<>();

        // Opretter et Media-objekt ud fra MP3-filens sti.
        // toURI().toString() konverterer filens sti til en URL, som JavaFX kan bruge.
        Media media = new Media(file.toURI().toString());

        // Opretter en MediaPlayer, som indlæser MP3-filen.
        // Vi behøver ikke afspille sangen for at finde dens længde.
        MediaPlayer player = new MediaPlayer(media);

        // Denne metode bliver kaldt, når JavaFX er færdig med at indlæse filen.
        player.setOnReady(() -> {

            // Henter sangens længde i sekunder.
            // getDuration() giver en Duration, og toSeconds() konverterer den til sekunder.
            // (int) konverterer resultatet fra double til int.
            int duration = (int) media.getDuration().toSeconds();

            // Giver CompletableFuture resultatet, så andre dele af programmet kan modtage det.
            future.complete(duration);

            // Frigiver MediaPlayerens ressourcer, da vi er færdige med den.
            player.dispose();
        });

        // Denne metode bliver kaldt, hvis der opstår en fejl under indlæsningen.
        player.setOnError(() -> {

            // Sender fejlen videre gennem CompletableFuture.
            future.completeExceptionally(player.getError());

            // Frigiver MediaPlayerens ressourcer.
            player.dispose();
        });

        // Returnerer CompletableFuture.
        // Resultatet bliver tilgængeligt, når MP3-filen er færdig med at indlæse.
        return future;
    }
}

