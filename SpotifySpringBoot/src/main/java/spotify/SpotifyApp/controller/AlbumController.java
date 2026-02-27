package spotify.SpotifyApp.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import spotify.SpotifyApp.base.Album;
import spotify.SpotifyApp.base.AlbumCollection;
import spotify.SpotifyApp.base.Track;
import spotify.SpotifyApp.service.SpotifyService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/albums")
public class AlbumController {

    private final SpotifyService spotifyService;

    public AlbumController(SpotifyService spotifyService) {
        this.spotifyService = spotifyService;
    }

    @GetMapping
    public String showAlbums(
            @RequestParam(required = false) String selectedAlbumId,
            @RequestParam(defaultValue = "album") String tab,
            Model model
    ) {
        model.addAttribute("albums", spotifyService.getAllAlbums());

        if ("album".equals(tab)) {
            if (selectedAlbumId != null) {
                Optional<Album> albumOpt = spotifyService.findAlbumById(selectedAlbumId);
                if (albumOpt.isPresent()) {
                    String albumStats = spotifyService.generateAlbumStats(albumOpt.get());
                    model.addAttribute("selectedAlbumStats", albumStats);
                    model.addAttribute("selectedAlbumId", selectedAlbumId);
                } else {
                    model.addAttribute("selectedAlbumStats", "<p>Select an album to see details</p>");
                }
            }
        } else if ("collection".equals(tab)) {
            String collectionStats = spotifyService.generateCollectionStats();
            model.addAttribute("collectionStats", collectionStats);
        } else if ("similar".equals(tab)) {
            List<String> mostFrequentArtistsId = spotifyService.getMostFrequentArtistsId();
            List<Track> similarTracks = spotifyService.getSimilarTracks();

            model.addAttribute("mostFrequentArtistsId", mostFrequentArtistsId);
            model.addAttribute("similarTracks", similarTracks);
        }


        model.addAttribute("currentTab", tab);

        return "albums";
    }

    @PostMapping("/add")
    public String addAlbum(@RequestParam("albumName") String albumName,
                           RedirectAttributes redirectAttrs) {
        boolean success = spotifyService.addAlbumByName(albumName);
        if (!success) {
            redirectAttrs.addFlashAttribute("errorMessage", "Album \"" + albumName + "\" not found in Spotify.");
        }
        return "redirect:/albums";
    }

    @PostMapping("/delete")
    public String deleteAlbum(@RequestParam("albumId") String albumId,
                              RedirectAttributes redirectAttrs) {
        spotifyService.removeAlbumById(albumId);
        redirectAttrs.addFlashAttribute("infoMessage", "Usunięto album z kolekcji.");
        return "redirect:/albums";
    }

    @GetMapping("/save-names")
    public String saveAlbumNames(RedirectAttributes redirectAttrs) {
        String filename = "collection.json";
        spotifyService.saveAlbumNames(filename);
        redirectAttrs.addFlashAttribute("infoMessage", "Zapisano listę nazw do pliku: " + filename);
        return "redirect:/albums?tab=collection";
    }

    @GetMapping("/load-names")
    public String loadAlbumNames(RedirectAttributes redirectAttrs) {
        String filename = "collection.json";
        spotifyService.loadAlbumNames(filename);
        redirectAttrs.addFlashAttribute("infoMessage", "Wczytano listę nazw z pliku i pobrano albumy z API.");
        return "redirect:/albums?tab=collection";
    }

    @GetMapping("/exportSingle")
    public String exportSingleAlbum(@RequestParam("albumId") String albumId,
                                    RedirectAttributes redirectAttrs) {
        Optional<Album> albumOpt = spotifyService.findAlbumById(albumId);
        if (albumOpt.isPresent()) {
            spotifyService.exportSingleAlbum(albumOpt.get());
            redirectAttrs.addFlashAttribute("infoMessage",
                    "Pomyślnie wyeksportowano album: " + albumOpt.get().getName());
        } else {
            redirectAttrs.addFlashAttribute("errorMessage",
                    "Nie znaleziono albumu o ID: " + albumId);
        }
        return "redirect:/albums";
    }

    @GetMapping("/filter-by-popularity")
    public String filterByPopularity(@RequestParam("popularity") int popularity, Model model) {
        spotifyService.filterAlbumsByPopularity(popularity);

        model.addAttribute("albums", spotifyService.getAllAlbums());
        model.addAttribute("currentTab", "filter");
        return "albums";
    }

    @GetMapping("/filter-by-genre")
    public String filterByGenre(@RequestParam("genre") String genre, Model model) {
        spotifyService.filterAlbumsByGenre(genre);

        model.addAttribute("albums", spotifyService.getAllAlbums());
        model.addAttribute("currentTab", "filter");
        return "albums";
    }

    @GetMapping("/filter-by-artist")
    public String filterByArtist(@RequestParam("artist") String artist, Model model) {
        spotifyService.filterAlbumsByArtist(artist);

        model.addAttribute("albums", spotifyService.getAllAlbums());
        model.addAttribute("currentTab", "filter");
        return "albums";
    }

    @GetMapping("/filter-by-name")
    public String filterByName(@RequestParam("name") String name, Model model) {
        spotifyService.filterAlbumsByName(name);

        model.addAttribute("albums", spotifyService.getAllAlbums());
        model.addAttribute("currentTab", "filter");
        return "albums";
    }

    @GetMapping("/filter-by-total-tracks")
    public String filterByTotalTracks(@RequestParam("tracks") int tracks, Model model) {
        spotifyService.filterAlbumsByTotalTracks(tracks);

        model.addAttribute("albums", spotifyService.getAllAlbums());
        model.addAttribute("currentTab", "filter");
        return "albums";
    }

    @GetMapping("/order-by-popularity")
    public String orderByPopularity(Model model) {
        spotifyService.orderAlbumsByPopularity();

        model.addAttribute("albums", spotifyService.getAllAlbums());
        model.addAttribute("currentTab", "filter");
        return "albums";
    }

    @GetMapping("/order-by-release-year")
    public String orderByReleaseYear(Model model) {
        spotifyService.orderAlbumsByReleaseYear();

        model.addAttribute("albums", spotifyService.getAllAlbums());
        model.addAttribute("currentTab", "filter");
        return "albums";
    }

    @GetMapping("/reset-filter")
    public String resetFilter(Model model) {
        spotifyService.resetCurrentCollection();

        model.addAttribute("albums", spotifyService.getAllAlbums());
        model.addAttribute("currentTab", "filter");
        return "albums";
    }





}
