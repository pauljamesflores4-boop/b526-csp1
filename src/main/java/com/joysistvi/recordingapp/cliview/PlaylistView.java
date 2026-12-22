
package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.service.PlaylistService;
import com.joysistvi.recordingapp.service.SongService;

import java.util.List;
import java.util.Scanner;

public class PlaylistView {

    private final PlaylistService playlistService;
    private final SongService songService;
    private final Scanner scanner;
    private int currentUserId;

    public PlaylistView(PlaylistService playlistService,
                        SongService songService,
                        Scanner scanner) {
        this.playlistService = playlistService;
        this.songService = songService;
        this.scanner = scanner;
    }

    // ================= ADMIN PLAYLIST MENU =================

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
            System.out.println("0. Go Back to Dashboard");

            choice = promptForInt("Enter your choice: ");

            switch (choice) {
                case 1 -> {
                    displayPlaylists(
                            "----- Active Playlists -----",
                            playlistService.getAllActivePlaylists()
                    );
                    pressEnterToContinue();
                }
                case 2 -> {
                    promptCreatePlaylist();
                    pressEnterToContinue();
                }
                case 3 -> {
                    promptUpdatePlaylist();
                    pressEnterToContinue();
                }
                case 4 -> {
                    promptSearchPlaylists();
                    pressEnterToContinue();
                }
                case 5 -> {
                    promptArchivePlaylist();
                    pressEnterToContinue();
                }
                case 6 -> {
                    promptRestorePlaylist();
                    pressEnterToContinue();
                }
                case 7 -> {
                    promptDeletePlaylist();
                    pressEnterToContinue();
                }
                case 0 -> System.out.println("Returning to Dashboard...");
                default -> {
                    System.out.println("Invalid Option. Please try again.");
                    pressEnterToContinue();
                }
            }

        } while (choice != 0);
    }

    public void handleAdminMenu() {
        handleMenu();
    }

    // ================= ADMIN CREATE PLAYLIST =================

    private void promptCreatePlaylist() {
        System.out.println("\n=== CREATE PLAYLIST ===");

        displayUsersPlaylistsOwnerHint();

        int userId = promptForInt("Enter owner User ID: ");

        promptCreatePlaylist(userId);
    }

    private void promptCreatePlaylist(int userId) {
        System.out.print("Enter playlist name: ");
        String name = scanner.nextLine().trim();

        if (playlistService.createPlaylist(name, userId)) {
            System.out.println("Playlist created successfully.");
        } else {
            System.out.println("Failed to create playlist.");
        }
    }

    private void displayUsersPlaylistsOwnerHint() {
        System.out.println("Enter the ID of the user who will own this playlist.");
    }

    // ================= UPDATE PLAYLIST =================

    private void promptUpdatePlaylist() {
        System.out.println("\n=== UPDATE PLAYLIST ===");

        displayPlaylists(
                "----- Active Playlists -----",
                playlistService.getAllActivePlaylists()
        );

        int id = promptForInt("Enter playlist ID to update: ");

        Playlist playlist = playlistService.findById(id);

        if (playlist == null) {
            System.out.println("Active playlist with ID " + id + " not found.");
            return;
        }

        String name = promptOptionalString(
                "Playlist Name", playlist.getName()
        );

        int userId = promptOptionalInt(
                "Owner User ID", playlist.getUserId()
        );

        if (playlistService.updatePlaylist(id, name, userId)) {
            System.out.println("Playlist updated successfully.");
        } else {
            System.out.println("Playlist update failed.");
        }
    }

    // ================= SEARCH PLAYLIST =================

    private void promptSearchPlaylists() {
        System.out.println("\n=== SEARCH PLAYLISTS ===");

        System.out.print("Enter playlist name keyword: ");
        String keyword = scanner.nextLine().trim();

        displayPlaylists(
                "----- Search Results -----",
                playlistService.searchPlaylists(keyword)
        );
    }

    // ================= ARCHIVE PLAYLIST =================

    private void promptArchivePlaylist() {
        System.out.println("\n=== ARCHIVE PLAYLIST ===");

        displayPlaylists(
                "----- Active Playlists -----",
                playlistService.getAllActivePlaylists()
        );

        int id = promptForInt("Enter playlist ID to archive: ");

        if (playlistService.archivePlaylist(id)) {
            System.out.println("Playlist archived successfully.");
        } else {
            System.out.println("Playlist was not archived: check the ID.");
        }
    }

    // ================= RESTORE PLAYLIST =================

    private boolean promptRestorePlaylist() {
        System.out.println("\n=== RESTORE PLAYLIST ===");

        List<Playlist> archivedPlaylists =
                playlistService.getAllArchivedPlaylists();

        displayPlaylists(
                "----- Archived Playlists -----",
                archivedPlaylists
        );

        if (archivedPlaylists == null || archivedPlaylists.isEmpty()) {
            System.out.println("There are no archived playlists to restore.");
            return false;
        }

        int id = promptForInt("Enter playlist ID to restore: ");

        if (playlistService.restorePlaylist(id)) {
            System.out.println("Playlist restored successfully.");
            return true;
        }

        System.out.println("Playlist was not restored: check the ID.");
        return false;
    }

    // ================= DELETE PLAYLIST =================

    private void promptDeletePlaylist() {
        System.out.println("\n=== DELETE PLAYLIST ===");

        displayPlaylists(
                "----- Active Playlists -----",
                playlistService.getAllActivePlaylists()
        );

        int id = promptForInt("Enter playlist ID to permanently delete: ");

        if (playlistService.deletePlaylist(id)) {
            System.out.println("Playlist permanently deleted.");
        } else {
            System.out.println("Playlist was not deleted: check the ID.");
        }
    }

    // ================= USER PLAYLIST MENU =================

    public void handleUserMenu(int userId) {
        currentUserId = userId;

        while (true) {
            System.out.println("\n=== MANAGE PLAYLIST ===");
            System.out.println("1. View Playlists");
            System.out.println("2. Create Playlist");
            System.out.println("3. Delete Playlist");
            System.out.println("0. Back");

            int choice = promptForInt("Choice: ");

            switch (choice) {
                case 1 -> {
                    handleViewUserPlaylists(currentUserId);
                    pressEnterToContinue();
                }
                case 2 -> {
                    promptCreatePlaylist(currentUserId);
                    pressEnterToContinue();
                }
                case 3 -> {
                    promptDeleteUserPlaylist(currentUserId);
                    pressEnterToContinue();
                }
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid Option. Please try again.");
            }
        }
    }

    // ================= VIEW USER PLAYLISTS =================

    public void handleViewUserPlaylists(int userId) {
        System.out.println("\n=== MY PLAYLISTS ===");

        List<Playlist> playlists =
                playlistService.getPlaylistsByUser(userId);

        displayPlaylists("----- My Active Playlists -----", playlists);
    }

    // ================= DELETE USER PLAYLIST =================

    public void promptDeleteUserPlaylist(int userId) {
        System.out.println("\n=== DELETE MY PLAYLIST ===");

        List<Playlist> playlists =
                playlistService.getPlaylistsByUser(userId);

        displayPlaylists("----- My Playlists -----", playlists);

        if (playlists == null || playlists.isEmpty()) {
            return;
        }

        int id = promptForInt("Enter playlist ID to delete: ");

        boolean ownedByUser = playlists.stream()
                .anyMatch(playlist -> playlist.getId() == id);

        if (!ownedByUser) {
            System.out.println("Playlist not found in your account.");
            return;
        }

        if (playlistService.deletePlaylist(id)) {
            System.out.println("Playlist deleted successfully.");
        } else {
            System.out.println("Failed to delete playlist.");
        }
    }

    // ================= MANAGE SONGS IN PLAYLIST =================

    public void handleManageSongsInPlaylist(int userId) {

        List<Playlist> playlists =
                playlistService.getPlaylistsByUser(userId);

        if (playlists == null || playlists.isEmpty()) {
            System.out.println("\nNo playlist found for this user. Please create a playlist first.");
            return;
        }

        displayPlaylists("----- My Playlists -----", playlists);

        int playlistId = promptForInt("Enter playlist ID: ");

        Playlist playlist = playlists.stream()
                .filter(p -> p.getId() == playlistId)
                .findFirst()
                .orElse(null);

        if (playlist == null) {
            System.out.println("Playlist not found.");
            return;
        }

        while (true) {
            System.out.println("\n=== MANAGE SONGS (" + playlist.getName() + ") ===");
            System.out.println("1. Add Song to Playlist");
            System.out.println("2. Remove Song from Playlist");
            System.out.println("0. Back");

            int choice = promptForInt("Choice: ");

            switch (choice) {
                case 1 -> {
                    printSongListTable(
                            "----- Available Songs -----",
                            songService.getAllActiveSongs()
                    );

                    int songId = promptForInt("Enter song ID to add: ");

                    if (playlistService.addSongToPlaylist(playlistId, songId)) {
                        System.out.println("Song added to playlist.");
                    } else {
                        System.out.println("Failed to add song to playlist.");
                    }
                }
                case 2 -> {
                    printSongListTable(
                            "----- Current Songs in Playlist -----",
                            playlistService.getSongsInPlaylist(playlistId)
                    );

                    int songId = promptForInt("Enter song ID to remove: ");

                    if (playlistService.removeSongFromPlaylist(playlistId, songId)) {
                        System.out.println("Song removed from playlist.");
                    } else {
                        System.out.println("Failed to remove song from playlist.");
                    }
                }
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid Option. Please try again.");
            }
        }
    }

    // ================= DISPLAY PLAYLIST TABLE =================

    private void displayPlaylists(String header, List<Playlist> playlists) {
        String border = "+------+----------------------------------------+---------+";

        System.out.println("\n" + header);
        System.out.println(border);

        System.out.printf("| %-4s | %-38s | %-7s |%n",
                "ID", "Playlist Name", "User ID");

        System.out.println(border);

        if (playlists == null || playlists.isEmpty()) {
            System.out.printf("| %-47s |%n", "No playlists found.");
        } else {
            for (Playlist playlist : playlists) {
                System.out.printf("| %-4d | %-38s | %-7d |%n",
                        playlist.getId(),
                        truncate(playlist.getName(), 38),
                        playlist.getUserId());
            }
        }

        System.out.println(border);
    }

    // ================= DISPLAY SONG TABLE =================

    private void printSongListTable(String header, List<Song> songs) {
        String border = "+------+----------------------------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-38s |%n", "ID", "Song Title");
        System.out.println(border);

        if (songs == null || songs.isEmpty()) {
            System.out.printf("| %-47s |%n", "No songs found.");
        } else {
            for (Song song : songs) {
                System.out.printf("| %-4d | %-38s |%n",
                        song.getId(),
                        truncate(song.getTitle(), 38));
            }
        }

        System.out.println(border);
    }

    // ================= INPUT HELPERS =================

    private String promptOptionalString(String label, String currentValue) {
        System.out.print(label + " [" + currentValue + "] (Enter to keep): ");

        String input = scanner.nextLine().trim();

        return input.isEmpty() ? currentValue : input;
    }

    private int promptOptionalInt(String label, int currentValue) {
        while (true) {
            System.out.print(label + " [" + currentValue + "] (Enter to keep): ");

            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                return currentValue;
            }

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a valid number or press Enter to keep.");
            }
        }
    }

    private int promptForInt(String promptMessage) {
        while (true) {
            System.out.print(promptMessage);

            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }

        if (text.length() <= maxLength) {
            return text;
        }

        return text.substring(0, maxLength - 3) + "...";
    }

    private void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
