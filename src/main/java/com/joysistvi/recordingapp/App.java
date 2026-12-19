package com.joysistvi.recordingapp;

import com.joysistvi.recordingapp.config.DbConnection;

import com.joysistvi.recordingapp.model.Artist;
import com.joysistvi.recordingapp.repository.ArtistRepository;
import com.joysistvi.recordingapp.repository.ArtistRepositoryImpl;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.AlbumRepositoryImpl;
import com.joysistvi.recordingapp.repository.SongRepository;
import com.joysistvi.recordingapp.repository.SongRepositoryImpl;

import com.joysistvi.recordingapp.service.ArtistService;
import com.joysistvi.recordingapp.service.ArtistServiceImpl;
import com.joysistvi.recordingapp.service.AlbumService;
import com.joysistvi.recordingapp.service.AlbumServiceImpl;
import com.joysistvi.recordingapp.service.SongService;
import com.joysistvi.recordingapp.service.SongServiceImpl;

import com.joysistvi.recordingapp.cliview.ArtistView;
import com.joysistvi.recordingapp.cliview.AlbumView;
import com.joysistvi.recordingapp.cliview.SongView;

import java.util.List;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {

        // SHARED DEPENDENCIES
        Scanner scanner = new Scanner(System.in);
        DbConnection dbConnection = new DbConnection();


        // ARTIST
        ArtistRepository artistRepository =
                new ArtistRepositoryImpl(dbConnection) {
                    @Override
                    public boolean restoreById(int id) {
                        return false;
                    }

                    @Override
                    public List<Artist> searchByName(String keyword) {
                        return List.of();
                    }

                    @Override
                    public Artist findById(int id) {
                        return null;
                    }
                };

        ArtistService artistService =
                new ArtistServiceImpl(artistRepository);

        ArtistView artistView =
                new ArtistView(artistService, scanner);


        // =========================
        // ALBUM
        // =========================

        AlbumRepository albumRepository =
                new AlbumRepositoryImpl(dbConnection);

        AlbumService albumService =
                new AlbumServiceImpl(albumRepository, artistRepository);

        AlbumView albumView =
                new AlbumView(albumService, scanner);


        // SONG

        SongRepository songRepository =
                new SongRepositoryImpl(dbConnection);
        SongService songService =
                new SongServiceImpl(songRepository, albumRepository);
        SongView songView =
                new SongView(songService, scanner);


        // MAIN MENU

        boolean running = true;
        while (running) {
            System.out.println("\n===== RECORDING STUDIO MANAGEMENT SYSTEM =====");
            System.out.println("1. Artist Management");
            System.out.println("2. Album Management");
            System.out.println("3. Song Management");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    artistView.handleMenu();
                    break;
                case "2":
                    albumView.handleMenu();
                    break;
                case "3":
                    songView.handleMenu();
                    break;
                case "4":
                    running = false;
                    System.out.println("Thank you for using the system!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }
}
