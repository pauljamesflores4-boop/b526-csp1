
package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Album;
import com.joysistvi.recordingapp.service.AlbumService;

import java.util.List;
import java.util.Scanner;

public class AlbumView {

    private final AlbumService albumService;
    private final Scanner scanner;

    public AlbumView(AlbumService albumService, Scanner scanner) {
        this.albumService = albumService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        boolean running = true;

        while (running) {
            System.out.println("\n===== ALBUM MENU =====");
            System.out.println("1. View Active Albums");
            System.out.println("2. Create Album");
            System.out.println("3. Update Album");
            System.out.println("4. Search Albums");
            System.out.println("5. Archive Album");
            System.out.println("6. Restore Album");
            System.out.println("7. Delete Album");
            System.out.println("8. Return to Main Menu");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    displayAllAlbums();
                    break;
                case "2":
                    promptCreateAlbum();
                    break;
                case "3":
                    promptUpdateAlbum();
                    break;
                case "4":
                    promptSearchAlbums();
                    break;
                case "5":
                    promptArchiveAlbum();
                    break;
                case "6":
                    promptRestoreAlbum();
                    break;
                case "7":
                    promptDeleteAlbum();
                    break;
                case "8":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    public void displayAllAlbums() {
        List<Album> albums = albumService.getAllActiveAlbums();

        System.out.println("\n===== ACTIVE ALBUMS =====");
        displayAlbumTable(albums);
    }

    public void displayArchivedAlbums() {
        List<Album> albums = albumService.getAllArchivedAlbums();

        System.out.println("\n===== ARCHIVED ALBUMS =====");
        displayAlbumTable(albums);
    }

    private void displayAlbumTable(List<Album> albums) {
        if (albums == null || albums.isEmpty()) {
            System.out.println("No albums found.");
            return;
        }

        System.out.printf("%-5s %-25s %-10s %-25s%n",
                "ID", "ALBUM NAME", "YEAR", "ARTIST");

        System.out.println("----------------------------------------------------------------");

        for (Album album : albums) {
            System.out.printf("%-5d %-25s %-10d %-25s%n",
                    album.getId(),
                    album.getName(),
                    album.getYear(),
                    album.getArtistName());
        }
    }

    public void promptCreateAlbum() {
        System.out.println("\n===== CREATE ALBUM =====");

        System.out.print("Album name: ");
        String name = scanner.nextLine();

        System.out.print("Release year: ");
        int year = readInteger();

        System.out.print("Artist ID: ");
        int artistId = readInteger();

        boolean success = albumService.createAlbum(name, year, artistId);

        System.out.println(success
                ? "Album created successfully."
                : "Failed to create album. Check your inputs.");
    }

    public void promptUpdateAlbum() {
        System.out.println("\n===== UPDATE ALBUM =====");

        displayAllAlbums();

        System.out.print("\nEnter album ID to update: ");
        int id = readInteger();

        Album album = albumService.getAlbumById(id);

        if (album == null) {
            System.out.println("Album not found.");
            return;
        }

        System.out.print("New album name: ");
        String name = scanner.nextLine();

        System.out.print("New release year: ");
        int year = readInteger();

        System.out.print("New artist ID: ");
        int artistId = readInteger();

        boolean success = albumService.updateAlbum(id, name, year, artistId);

        System.out.println(success
                ? "Album updated successfully."
                : "Failed to update album.");
    }

    public void promptDeleteAlbum() {
        System.out.println("\n===== DELETE ALBUM =====");

        displayAllAlbums();

        System.out.print("\nEnter album ID to permanently delete: ");
        int id = readInteger();

        System.out.print("Are you sure? (Y/N): ");
        String confirmation = scanner.nextLine();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        boolean success = albumService.deleteAlbum(id);

        System.out.println(success
                ? "Album permanently deleted."
                : "Failed to delete album.");
    }

    public void promptArchiveAlbum() {
        System.out.println("\n===== ARCHIVE ALBUM =====");

        displayAllAlbums();

        System.out.print("\nEnter album ID to archive: ");
        int id = readInteger();

        boolean success = albumService.archiveAlbum(id);

        System.out.println(success
                ? "Album archived successfully."
                : "Failed to archive album. Check the album ID.");
    }

    public void promptRestoreAlbum() {
        System.out.println("\n===== RESTORE ALBUM =====");

        displayArchivedAlbums();

        List<Album> archivedAlbums = albumService.getAllArchivedAlbums();

        if (archivedAlbums == null || archivedAlbums.isEmpty()) {
            System.out.println("There are no archived albums to restore.");
            return;
        }

        System.out.print("\nEnter album ID to restore: ");
        int id = readInteger();

        boolean success = albumService.restoreAlbum(id);

        System.out.println(success
                ? "Album restored successfully."
                : "Failed to restore album. Check the album ID.");
    }

    public void promptSearchAlbums() {
        System.out.println("\n===== SEARCH ALBUMS =====");

        System.out.print("Enter album name keyword: ");
        String keyword = scanner.nextLine();

        List<Album> albums = albumService.searchAlbums(keyword);

        System.out.println("\n===== SEARCH RESULTS =====");
        displayAlbumTable(albums);
    }

    private int readInteger() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number. Please enter a valid integer.");
            return -1;
        }
    }
}
