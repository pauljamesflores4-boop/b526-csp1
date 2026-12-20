
package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.service.PlaylistService;

import java.util.List;
import java.util.Scanner;

public class PlaylistView {

    private final PlaylistService playlistService;
    private final Scanner scanner;

    public PlaylistView(PlaylistService playlistService, Scanner scanner) {
        this.playlistService = playlistService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        int choice;

        do {
            System.out.println("\n===== PLAYLIST MANAGEMENT =====");
            System.out.println("1. View Active Playlists");
            System.out.println("2. Create Playlist");
            System.out.println("3. Update Playlist");
            System.out.println("4. Search Playlists");
            System.out.println("5. Archive Playlist");
            System.out.println("6. Restore Playlist");
            System.out.println("7. Permanently Delete Playlist");
            System.out.println("8. Go Back to Dashboard");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {
                case 1:
                    displayAllPlaylists();
                    break;
                case 2:
                    promptCreatePlaylist();
                    break;
                case 3:
                    promptUpdatePlaylist();
                    break;
                case 4:
                    promptSearchPlaylists();
                    break;
                case 5:
                    promptArchivePlaylist();
                    break;
                case 6:
                    promptRestorePlaylist();
                    break;
                case 7:
                    promptDeletePlaylist();
                    break;
                case 8:
                    System.out.println("Returning to dashboard...");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 8);
    }

    public void displayAllPlaylists() {
        List<Playlist> playlists = playlistService.getAllActivePlaylists();

        System.out.println("\n===== ACTIVE PLAYLISTS =====");

        if (playlists.isEmpty()) {
            System.out.println("No active playlists found.");
            return;
        }

        for (Playlist playlist : playlists) {
            System.out.println(
                    "ID: " + playlist.getId()
                            + " | Name: " + playlist.getName()
                            + " | User ID: " + playlist.getUserId()
            );
        }
    }

    public void displayArchivedPlaylists() {
        List<Playlist> playlists = playlistService.getAllArchivedPlaylists();

        System.out.println("\n===== ARCHIVED PLAYLISTS =====");

        if (playlists.isEmpty()) {
            System.out.println("No archived playlists found.");
            return;
        }

        for (Playlist playlist : playlists) {
            System.out.println(
                    "ID: " + playlist.getId()
                            + " | Name: " + playlist.getName()
                            + " | User ID: " + playlist.getUserId()
            );
        }
    }

    public void promptCreatePlaylist() {
        System.out.println("\n===== CREATE PLAYLIST =====");

        System.out.print("Enter playlist name: ");
        String name = scanner.nextLine();

        System.out.print("Enter owner user ID: ");
        int userId = readInt();

        if (playlistService.createPlaylist(name, userId)) {
            System.out.println("Playlist created successfully!");
        } else {
            System.out.println("Failed to create playlist.");
        }
    }

    public void promptUpdatePlaylist() {
        System.out.println("\n===== UPDATE PLAYLIST =====");

        System.out.print("Enter playlist ID: ");
        int id = readInt();

        System.out.print("Enter new playlist name: ");
        String name = scanner.nextLine();

        System.out.print("Enter new owner user ID: ");
        int userId = readInt();

        if (playlistService.updatePlaylist(id, name, userId)) {
            System.out.println("Playlist updated successfully!");
        } else {
            System.out.println("Failed to update playlist.");
        }
    }

    public void promptSearchPlaylists() {
        System.out.println("\n===== SEARCH PLAYLISTS =====");

        System.out.print("Enter playlist name or keyword: ");
        String keyword = scanner.nextLine();

        List<Playlist> playlists = playlistService.searchPlaylists(keyword);

        if (playlists.isEmpty()) {
            System.out.println("No matching playlists found.");
            return;
        }

        for (Playlist playlist : playlists) {
            System.out.println(
                    "ID: " + playlist.getId()
                            + " | Name: " + playlist.getName()
                            + " | User ID: " + playlist.getUserId()
            );
        }
    }

    public void promptArchivePlaylist() {
        System.out.println("\n===== ARCHIVE PLAYLIST =====");

        System.out.print("Enter playlist ID: ");
        int id = readInt();

        if (playlistService.archivePlaylist(id)) {
            System.out.println("Playlist archived successfully!");
        } else {
            System.out.println("Failed to archive playlist.");
        }
    }

    public void promptRestorePlaylist() {
        System.out.println("\n===== RESTORE PLAYLIST =====");

        // Display archived playlists first
        displayArchivedPlaylists();

        List<Playlist> archivedPlaylists =
                playlistService.getAllArchivedPlaylists();

        if (archivedPlaylists.isEmpty()) {
            System.out.println("There are no playlists to restore.");
            return;
        }

        System.out.print("Enter playlist ID to restore: ");
        int id = readInt();

        if (playlistService.restorePlaylist(id)) {
            System.out.println("Playlist restored successfully!");
        } else {
            System.out.println("Failed to restore playlist.");
        }
    }

    public void promptDeletePlaylist() {
        System.out.println("\n===== DELETE PLAYLIST =====");

        System.out.print("Enter playlist ID: ");
        int id = readInt();

        if (playlistService.deletePlaylist(id)) {
            System.out.println("Playlist permanently deleted!");
        } else {
            System.out.println("Failed to delete playlist.");
        }
    }

    private int readInt() {
        while (true) {
            String input = scanner.nextLine();

            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
    }
}
