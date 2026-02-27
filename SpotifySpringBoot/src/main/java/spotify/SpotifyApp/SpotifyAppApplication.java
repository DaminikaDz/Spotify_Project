package spotify.SpotifyApp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import spotify.SpotifyApp.base.Album;
import spotify.SpotifyApp.base.AlbumCollection;
import spotify.SpotifyApp.connect.SpotifyAuthorization;
import spotify.SpotifyApp.fetcher.AlbumFetcher;

@SpringBootApplication
public class SpotifyAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpotifyAppApplication.class, args);
	}

}
