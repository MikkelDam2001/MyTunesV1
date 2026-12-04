package com.sea.mytunesv1.BLL.Song;

// Project imports
import com.sea.mytunesv1.BE.Song;

// Java imports
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SongSearcher {

    public List<Song> search(List<Song> allSongs, String query) {

        //her laves en ny arrayliste til at opbevare de returnerede sammenlignede sange som passer
        List<Song> searchResult = new ArrayList<>();

        //her tjekkes for hver sang i allsongs (sangliste) for sammenligningen af query og song.
        for(Song song : allSongs){
            if (compareToSongTitle(query, song) || compareToSongArtist(query, song)){
                searchResult.add(song);
            }
        }
        //her returneres de returnerede sammenlignede sange som passer
        return searchResult;

    }

    //ingen ide hvorfor det skal være static
    //her tjekker man om query er ens/indeholder i forhold til titel og returnerer true eller false
    private boolean compareToSongTitle(String query, Song song) {
        return song.getTitle().toLowerCase().contains(query.toLowerCase());
    }

    private boolean compareToSongArtist(String query, Song song){
        return song.getArtist().toLowerCase().contains(query.toLowerCase());
    }

}
