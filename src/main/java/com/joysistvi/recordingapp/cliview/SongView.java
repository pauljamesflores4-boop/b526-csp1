package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.service.SongService;

import java.util.List;
import java.util.Scanner;

public class SongView {

    private final SongService songService;
    private final Scanner scanner;

    public SongView(SongService songService, Scanner scanner) {
        this.songService = songService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        boolean running = true;

        while (running) {
            System.out.println("\n===== SONG MENU =====");
            System.out.println("1. View Active Songs");
            System.out.println("2. Create Song");
            System.out.println("3. Update Song");
            System.out.println("4. Search Songs");
            System.out.println("5. Archive Song");
            System.out.println("6. Restore Song");
            System.out.println("7. Delete Song");
            System.out.println("8. Return to Main Menu");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    displayAllSongs();
                    break;
                case "2":
                    promptCreateSong();
                    break;
                case "3":
                    promptUpdateSong();
                    break;
                case "4":
                    promptSearchSongs();
                    break;
                case "5":
                    promptArchiveSong();
                    break;
                case "6":
                    promptRestoreSong();
                    break;
                case "7":
                    promptDeleteSong();
                    break;
                case "8":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    public void displayAllSongs() {
        List<Song> songs = songService.getAllActiveSongs();

        System.out.println("\n===== ACTIVE SONGS =====");
        displaySongTable(songs);
    }

    public void displayArchivedSongs() {
        List<Song> songs = songService.getAllArchivedSongs();

        System.out.println("\n===== ARCHIVED SONGS =====");
        displaySongTable(songs);
    }

    private void displaySongTable(List<Song> songs) {
        if (songs == null || songs.isEmpty()) {
            System.out.println("No songs found.");
            return;
        }

        System.out.printf("%-5s %-25s %-15s %-10s %-25s%n",
                "ID", "TITLE", "GENRE", "LENGTH", "ALBUM");

        System.out.println("--------------------------------------------------------------------------------");

        for (Song song : songs) {
            System.out.printf("%-5d %-25s %-15s %-10s %-25s%n",
                    song.getId(),
                    song.getTitle(),
                    song.getGenre(),
                    song.getLength(),
                    song.getAlbumName());
        }
    }

    public void promptCreateSong() {
        System.out.println("\n===== CREATE SONG =====");

        System.out.print("Song title: ");
        String title = scanner.nextLine();

        System.out.print("Genre: ");
        String genre = scanner.nextLine();

        System.out.print("Song length (e.g. 3:45): ");
        String length = scanner.nextLine();

        System.out.print("Album ID: ");
        int albumId = readInteger();

        boolean success = songService.createSong(
                title, genre, length, albumId
        );

        System.out.println(success
                ? "Song created successfully."
                : "Failed to create song. Check your inputs.");
    }

    public void promptUpdateSong() {
        System.out.println("\n===== UPDATE SONG =====");

        displayAllSongs();

        System.out.print("\nEnter song ID to update: ");
        int id = readInteger();

        Song song = songService.getSongById(id);

        if (song == null) {
            System.out.println("Song not found.");
            return;
        }

        System.out.print("New song title: ");
        String title = scanner.nextLine();

        System.out.print("New genre: ");
        String genre = scanner.nextLine();

        System.out.print("New song length (e.g. 3:45): ");
        String length = scanner.nextLine();

        System.out.print("New album ID: ");
        int albumId = readInteger();

        boolean success = songService.updateSong(
                id, title, genre, length, albumId
        );

        System.out.println(success
                ? "Song updated successfully."
                : "Failed to update song.");
    }

    public void promptDeleteSong() {
        System.out.println("\n===== DELETE SONG =====");

        displayAllSongs();

        System.out.print("\nEnter song ID to permanently delete: ");
        int id = readInteger();

        System.out.print("Are you sure? (Y/N): ");
        String confirmation = scanner.nextLine();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        boolean success = songService.deleteSong(id);

        System.out.println(success
                ? "Song permanently deleted."
                : "Failed to delete song.");
    }

    public void promptArchiveSong() {
        System.out.println("\n===== ARCHIVE SONG =====");

        displayAllSongs();

        System.out.print("\nEnter song ID to archive: ");
        int id = readInteger();

        boolean success = songService.archiveSong(id);

        System.out.println(success
                ? "Song archived successfully."
                : "Failed to archive song. Check the song ID.");
    }

    public void promptRestoreSong() {
        System.out.println("\n===== RESTORE SONG =====");

        displayArchivedSongs();

        List<Song> archivedSongs = songService.getAllArchivedSongs();

        if (archivedSongs == null || archivedSongs.isEmpty()) {
            System.out.println("There are no archived songs to restore.");
            return;
        }

        System.out.print("\nEnter song ID to restore: ");
        int id = readInteger();

        boolean success = songService.restoreSong(id);

        System.out.println(success
                ? "Song restored successfully."
                : "Failed to restore song. Check the song ID.");
    }

    public void promptSearchSongs() {
        System.out.println("\n===== SEARCH SONGS =====");

        System.out.print("Enter song title keyword: ");
        String keyword = scanner.nextLine();

        List<Song> songs = songService.searchSongs(keyword);

        System.out.println("\n===== SEARCH RESULTS =====");
        displaySongTable(songs);
    }

    // Helper method for integer input
    private int readInteger() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number. Please enter a valid integer.");
            return -1;
        }
    }
}
