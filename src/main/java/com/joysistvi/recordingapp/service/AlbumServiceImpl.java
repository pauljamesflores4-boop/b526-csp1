
package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Album;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.ArtistRepository;

import java.util.List;

public class AlbumServiceImpl implements AlbumService {

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;

    public AlbumServiceImpl(
            AlbumRepository albumRepository,
            ArtistRepository artistRepository) {

        this.albumRepository = albumRepository;
        this.artistRepository = artistRepository;
    }

    @Override
    public List<Album> getAllActiveAlbums() {
        return albumRepository.findAllActive();
    }

    @Override
    public List<Album> getAllArchivedAlbums() {
        return albumRepository.findAllArchived();
    }

    @Override
    public Album getAlbumById(int id) {

        if (id <= 0) {
            System.out.println("Invalid album ID.");
            return null;
        }

        return albumRepository.findById(id);
    }

    @Override
    public boolean createAlbum(String name, int year, int artistId) {

        if (name == null || name.trim().isEmpty()) {
            System.out.println("Album name cannot be empty.");
            return false;
        }

        if (year < 1900 || year > 2100) {
            System.out.println("Year must be between 1900 and 2100.");
            return false;
        }

        if (artistId <= 0) {
            System.out.println("Invalid artist ID.");
            return false;
        }

        if (artistRepository.findById(artistId) == null) {
            System.out.println("Artist does not exist.");
            return false;
        }

        Album album = new Album(name.trim(), year, artistId);

        return albumRepository.save(album);
    }

    @Override
    public boolean updateAlbum(
            int id, String name, int year, int artistId) {

        if (id <= 0) {
            System.out.println("Invalid album ID.");
            return false;
        }

        if (name == null || name.trim().isEmpty()) {
            System.out.println("Album name cannot be empty.");
            return false;
        }

        if (year < 1900 || year > 2100) {
            System.out.println("Year must be between 1900 and 2100.");
            return false;
        }

        if (artistId <= 0) {
            System.out.println("Invalid artist ID.");
            return false;
        }

        if (artistRepository.findById(artistId) == null) {
            System.out.println("Artist does not exist.");
            return false;
        }

        Album album = new Album(name.trim(), year, artistId);
        album.setId(id);

        return albumRepository.update(album);
    }

    @Override
    public boolean deleteAlbum(int id) {

        if (id <= 0) {
            System.out.println("Invalid album ID.");
            return false;
        }

        return albumRepository.deleteById(id);
    }

    @Override
    public boolean archiveAlbum(int id) {

        if (id <= 0) {
            System.out.println("Invalid album ID.");
            return false;
        }

        return albumRepository.archiveById(id);
    }

    @Override
    public boolean restoreAlbum(int id) {

        if (id <= 0) {
            System.out.println("Invalid album ID.");
            return false;
        }

        return albumRepository.restoreById(id);
    }

    @Override
    public List<Album> searchAlbums(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Search keyword cannot be empty.");
            return List.of();
        }

        return albumRepository.searchByName(keyword.trim());
    }
}
