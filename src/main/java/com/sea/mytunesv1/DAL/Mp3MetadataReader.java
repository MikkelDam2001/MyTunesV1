package com.sea.mytunesv1.DAL;

// JavaFX imports
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

// Java imports
import java.io.File;
import java.util.concurrent.CompletableFuture;



public class Mp3MetadataReader {

    // Finder MP3-filens længde i sekunder.
    // CompletableFuture gør det muligt at hente resultatet asynkront.
    // CompletableFuture gør det muligt at fortsætte programmet,
    // mens MP3-filen indlæses, og modtage resultatet, når det er klar.
    public CompletableFuture<Integer> getDuration(File file) {

        // Opretter et CompletableFuture til sangens længde.
        CompletableFuture<Integer> future = new CompletableFuture<>();

        // Opretter et Media-objekt ud fra filens sti.
        Media media = new Media(file.toURI().toString());

        // Opretter en MediaPlayer til indlæsning af filen.
        MediaPlayer player = new MediaPlayer(media);

        // Køres, når filen er færdig med at indlæse.
        player.setOnReady(() -> {

            // Henter sangens længde i hele sekunder (og gjort fra double til int (f.eks. 231,56 til 231).
            int duration = (int) media.getDuration().toSeconds();

            // Returnerer resultatet gennem CompletableFuture.
            future.complete(duration);

            // Frigiver MediaPlayerens ressourcer.
            player.dispose();
        });

        // Køres, hvis der opstår en fejl under indlæsningen.
        player.setOnError(() -> {

            // Sender fejlen videre gennem CompletableFuture.
            future.completeExceptionally(player.getError());

            // Frigiver MediaPlayerens ressourcer.
            player.dispose();
        });

        // Returnerer CompletableFuture med sangens længde.
        return future;
    }
}

