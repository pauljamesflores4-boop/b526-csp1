
package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.repository.SongRepository;
import com.joysistvi.recordingapp.repository.AlbumRepository;

import java.util.List;

public class SongServiceImpl implements SongService {

    private final SongRepository songRepository;
    private final AlbumRepository albumRepository;

    // Constructor injection
    public SongServiceImpl(SongRepository songRepository,
                           AlbumRepository albumRepository) {
        this.songRepository = songRepository;
        this.albumRepository = albumRepository;
    }

    @Override
    public List<Song> getAllActiveSongs() {
        return songRepository.findAllActive();
    }

    @Override
    public List<Song> getAllArchivedSongs() {
        return songRepository.findAllArchived();
    }

    @Override
    public Song getSongById(int id) {
        if (id <= 0) {
            System.out.println("Invalid song ID. ID must be positive.");
            return null;
        }

        return songRepository.findById(id);
    }

    @Override
    public boolean createSong(String title, String genre,
                              String length, int albumId) {

        if (!isValidSongDetails(title, genre, length, albumId)) {
            return false;
        }

        if (!albumExists(albumId)) {
            System.out.println("Invalid album ID. Album does not exist.");
            return false;
        }

        Song song = new Song(
                title.trim(),
                genre.trim(),
                length.trim(),
                albumId
        );

        return songRepository.save(song);
    }

    @Override
    public boolean updateSong(int id, String title, String genre,
                              String length, int albumId) {

        if (id <= 0) {
            System.out.println("Invalid song ID. ID must be positive.");
            return false;
        }

        if (!isValidSongDetails(title, genre, length, albumId)) {
            return false;
        }

        if (!albumExists(albumId)) {
            System.out.println("Invalid album ID. Album does not exist.");
            return false;
        }

        Song song = new Song(
                title.trim(),
                genre.trim(),
                length.trim(),
                albumId
        );

        song.setId(id);

        return songRepository.update(song);
    }

    @Override
    public boolean deleteSong(int id) {
        if (id <= 0) {
            System.out.println("Invalid song ID. ID must be positive.");
            return false;
        }

        return songRepository.deleteById(id);
    }

    @Override
    public boolean archiveSong(int id) {
        if (id <= 0) {
            System.out.println("Invalid song ID. ID must be positive.");
            return false;
        }

        return songRepository.archiveById(id);
    }

    @Override
    public boolean restoreSong(int id) {
        if (id <= 0) {
            System.out.println("Invalid song ID. ID must be positive.");
            return false;
        }

        return songRepository.restoreById(id);
    }

    @Override
    public List<Song> searchSongs(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Search keyword cannot be blank.");
            return List.of();
        }

        return songRepository.searchByTitle(keyword.trim());
    }

    // Validate song details
    private boolean isValidSongDetails(String title, String genre,
                                       String length, int albumId) {

        if (title == null || title.trim().isEmpty()) {
            System.out.println("Song title cannot be blank.");
            return false;
        }

        if (genre == null || genre.trim().isEmpty()) {
            System.out.println("Song genre cannot be blank.");
            return false;
        }

        if (length == null || length.trim().isEmpty()) {
            System.out.println("Song length cannot be blank.");
            return false;
        }

        if (albumId <= 0) {
            System.out.println("Invalid album ID. ID must be positive.");
            return false;
        }

        return true;
    }

    // Check if album exists
    private boolean albumExists(int albumId) {
        return albumRepository.findById(albumId) != null;
    }
}
