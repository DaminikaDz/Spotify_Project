package spotify.SpotifyApp.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import spotify.SpotifyApp.base.Album;
import spotify.SpotifyApp.base.AlbumCollection;
import spotify.SpotifyApp.base.Track;
import spotify.SpotifyApp.connect.SpotifyAuthorization;
import spotify.SpotifyApp.fetcher.AlbumFetcher;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.List;

@Service
public class SpotifyService {

    private final AlbumCollection albumCollection = new AlbumCollection();
    private static final String BASE_PATH_COLLECTION = System.getProperty("user.dir") + "/library/loadedCollections";
    private static final String BASE_PATH_ALBUMS = System.getProperty("user.dir") + "/library/exportedAlbums";
    private static final String CLIENT_ID = "1b20d9e2c8394936af2aacddd724b24d";
    private static final String CLIENT_SECRET = "81e9a52248e246e9ba383782ae2941e0";

    private AlbumCollection originalCollection;
    private AlbumCollection currentCollection;

    public SpotifyService() {
        this.originalCollection = new AlbumCollection();
        this.currentCollection = new AlbumCollection();

        SpotifyAuthorization spotifyAuthorization = new SpotifyAuthorization();
        String accessToken = spotifyAuthorization.getAccessToken(CLIENT_ID, CLIENT_SECRET);

        // Przykladowe albumy zeby juz bylo pare albumow na poczatek
        //Album album = AlbumFetcher.fetchAlbum("thriller", accessToken);
        //album.setExtendedInformation(accessToken);
        //originalCollection.addAlbum(album);
        //currentCollection.addAlbum(album);

        //album = AlbumFetcher.fetchAlbum("self control laura", accessToken);
        //album.setExtendedInformation(accessToken);
        //albumCollection.addAlbum(album);

        //album = AlbumFetcher.fetchAlbum("brat", accessToken);
        //album.setExtendedInformation(accessToken);
        //albumCollection.addAlbum(album);

        //album = AlbumFetcher.fetchAlbum("good kid maad city", accessToken);
        //album.setExtendedInformation(accessToken);
        //originalCollection.addAlbum(album);
        //currentCollection.addAlbum(album);
    }

    public List<Album> getAllAlbums() {
        return currentCollection.getAlbums();
    }

    public boolean  addAlbumByName(String albumName) {
        SpotifyAuthorization spotifyAuthorization = new SpotifyAuthorization();
        String accessToken = spotifyAuthorization.getAccessToken(CLIENT_ID, CLIENT_SECRET);

        Album album = AlbumFetcher.fetchAlbum(albumName, accessToken);
        if (album != null) {
            album.setExtendedInformation(accessToken);
            originalCollection.addAlbum(album);
            currentCollection.addAlbum(album);
            return true;
        } else {
            return false;
        }
    }

    public void removeAlbumById(String albumId) {
        List<Album> updatedOrig = originalCollection.getAlbums().stream()
                .filter(album -> !album.getId().equals(albumId))
                .toList();
        originalCollection.setAlbums(new ArrayList<>(updatedOrig));

        List<Album> updatedCurr = currentCollection.getAlbums().stream()
                .filter(album -> !album.getId().equals(albumId))
                .toList();
        currentCollection.setAlbums(new ArrayList<>(updatedCurr));

    }

    public void saveAlbumNames(String filename) {
        ObjectMapper mapper = new ObjectMapper();

        List<String> albumNames = currentCollection.getAlbums().stream()
                .map(Album::getName)
                .toList();

        if (albumNames.isEmpty()) {
            System.out.println("Error: No albums to save.");
            return;
        }
        File file = new File(BASE_PATH_COLLECTION, filename);
        file.getParentFile().mkdirs();

        try {
            mapper.writeValue(file, albumNames);
            System.out.println("Saved collection to file: " + file.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadAlbumNames(String filename) {
        ObjectMapper mapper = new ObjectMapper();
        File file = new File(BASE_PATH_COLLECTION, filename);

        if (!file.exists()) {
            System.out.println("Error: The collection folder does not exist. Unable to load albums.");
            return;
        }
        try {
            List<String> albumNames = mapper.readValue(
                    file,
                    new TypeReference<List<String>>() {}
            );
            System.out.println("Loaded the collection from file:" + file.getAbsolutePath());

            SpotifyAuthorization spotifyAuthorization = new SpotifyAuthorization();
            String accessToken = spotifyAuthorization.getAccessToken(CLIENT_ID, CLIENT_SECRET);

            this.originalCollection.setAlbums(new ArrayList<>());
            this.currentCollection.setAlbums(new ArrayList<>());

            for (String name : albumNames) {
                Album album = AlbumFetcher.fetchAlbum(name, accessToken);
                if (album != null) {
                    album.setExtendedInformation(accessToken);
                    originalCollection.addAlbum(album);
                    currentCollection.addAlbum(album);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void exportSingleAlbum(Album album) {
        String albumName = album.getName();

        String shortName = albumName.length() > 10 ? albumName.substring(0, 10) : albumName;

        shortName = shortName.replaceAll("[\\\\/:*?\"<>|,]", ""); // Usuwa przecinki i inne znaki

        shortName = shortName.trim().replaceAll("\\s+", "_");

        File albumsFolder = new File(BASE_PATH_ALBUMS);
        if (!albumsFolder.exists()) {
            albumsFolder.mkdirs();
        }

        File outFile = new File(albumsFolder, shortName + "_info.txt");

        try (PrintWriter pw = new PrintWriter(outFile)) {
            pw.println("Album Name: " + album.getName());
            pw.println("Release Year: " + album.getReleaseYear());
            pw.println("Artists: " + String.join(", ", album.getArtists()));
            pw.println("Popularity: " + album.getPopularity());
            pw.println("Total Tracks: " + album.getTotalTracks());

            if (album.getTracks() != null) {
                pw.println("Tracks:");
                album.getTracks().forEach(t ->
                        pw.println("  - " + t.getName() + " (popularity: " + t.getPopularity() + ")")
                );
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("Saved album to file: " + outFile.getAbsolutePath());
    }


    public Optional<Album> findAlbumById(String albumId) {
        return currentCollection.getAlbums().stream()
                .filter(a -> a.getId().equals(albumId))
                .findFirst();
    }

    public void filterAlbumsByPopularity(int popularity) {
        this.currentCollection = this.currentCollection.filterAlbumsByPopularity(popularity);
    }

    public void filterAlbumsByGenre(String genre) {
        this.currentCollection = this.currentCollection.filterAlbumsByGenre(genre);
    }

    public void filterAlbumsByArtist(String artist) {
        this.currentCollection = this.currentCollection.filterAlbumsByArtist(artist);
    }

    public void filterAlbumsByName(String name) {
        this.currentCollection = this.currentCollection.filterAlbumsByName(name);
    }

    public void filterAlbumsByTotalTracks(int length) {
        this.currentCollection = this.currentCollection.filterAlbumsByTotalTracks(length);
    }

    public void orderAlbumsByPopularity() {
        this.currentCollection = this.currentCollection.orderAlbumsByPopularity();
    }

    public void orderAlbumsByReleaseYear() {
        this.currentCollection = this.currentCollection.orderAlbumsByReleaseYear();
    }

    public void resetCurrentCollection() {
        this.currentCollection = new AlbumCollection(
                new ArrayList<>(originalCollection.getAlbums())
        );
    }


    public String generateCollectionStats() {
        StringBuilder sb = new StringBuilder("<h2>Collection Statistics</h2>");
        sb.append("<p>Total tracks: ").append(currentCollection.getTotalTracks()).append("</p>");
        sb.append("<p>Average track duration: ").append(currentCollection.getAverageTrackDuration()).append("</p>");
        sb.append("<p>Average album duration: ").append(currentCollection.getAverageAlbumDuration()).append("</p>");
        sb.append("<p>Most popular track: ").append(currentCollection.getMostPopularTrack()).append("</p>");
        sb.append("<p>Most frequent artist: ").append(currentCollection.getMostFrequentArtist()).append("</p>");
        sb.append("<p>Most frequent genre: ").append(currentCollection.getMostFrequentGenre()).append("</p>");
        sb.append("<p>Average popularity: ").append(currentCollection.getAveragePopularity()).append("</p>");
        sb.append("<p>Average track number: ").append(currentCollection.getAverageTrackNumber()).append("</p>");
        return sb.toString();
    }

    public String generateAlbumStats(Album album) {
        List<String> artistList = album.getArtists();
        Set<String> genreSet = album.getGenres();
        List<String> genreList = (genreSet == null) ? List.of() : new ArrayList<>(genreSet);

        String artistsStr = String.join(", ", artistList);
        String genresStr = String.join(", ", genreList);
        if (genresStr.isEmpty()) {
            genresStr = "-";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("<h2>Album Information</h2>");
        sb.append("<img src=\"").append(album.getImageUrl()).append("\" alt=\"Album cover\" style=\"width:200px;height:auto;\"/>");
        sb.append("<p>Name: ").append(album.getName()).append("</p>");
        sb.append("<p>Artists: ").append(artistsStr).append("</p>");
        sb.append("<p>Release Year: ").append(album.getReleaseYear()).append("</p>");
        sb.append("<p>Genres: ").append(genresStr).append("</p>");
        sb.append("<p>Total Number of Tracks: ").append(album.getTotalTracks()).append("</p>");
        sb.append("<p>Popularity: ").append(album.getPopularity()).append("</p>");

        AlbumCollection singleAlbumColl = new AlbumCollection();
        singleAlbumColl.addAlbum(album);
        sb.append("<hr/>");
        sb.append("<p>Most popular track in this album: ").append(singleAlbumColl.getMostPopularTrack()).append("</p>");
        sb.append("<p>Average track duration: ").append(singleAlbumColl.getAverageTrackDuration()).append("</p>");

        return sb.toString();
    }
    public List<String> getMostFrequentArtistsId() {
        return currentCollection.getMostFrequentArtistsId();
    }

    public List<Track> getSimilarTracks() {
        SpotifyAuthorization spotifyAuthorization = new SpotifyAuthorization();
        String accessToken = spotifyAuthorization.getAccessToken(CLIENT_ID, CLIENT_SECRET);
        return currentCollection.getSimilarTracks(accessToken);
    }

}
