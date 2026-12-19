package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Album;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class AlbumRepositoryImpl implements AlbumRepository {

    private final DbConnection dbConnection;

    public AlbumRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Album> findAllActive() {

        String query = """
            SELECT albums.*, artists.name AS artist_name
            FROM albums
            JOIN artists ON albums.artist_id = artists.id
            WHERE albums.is_archived = 0
            """;

        return getAlbums(query, null);
    }

    @Override
    public List<Album> findAllArchived() {

        String query = """
            SELECT albums.*, artists.name AS artist_name
            FROM albums
            JOIN artists ON albums.artist_id = artists.id
            WHERE albums.is_archived = 1
            """;

        return getAlbums(query, null);
    }

    private List<Album> getAlbums(String query, String parameter) {

        List<Album> albums = new ArrayList<>();

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(query)) {

            if (parameter != null) {
                preparedStatement.setString(1, parameter);
            }

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {

                    Album album = new Album(
                            resultSet.getInt("id"),
                            resultSet.getString("name"),
                            resultSet.getInt("year"),
                            resultSet.getInt("artist_id"),
                            resultSet.getString("artist_name"),
                            resultSet.getBoolean("is_archived")
                    );

                    albums.add(album);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving albums: " + e.getMessage());
        }

        return albums;
    }

    // Insert a new album
    @Override
    public boolean save(Album album) {

        String query = """
            INSERT INTO albums (name, year, artist_id, is_archived)
            VALUES (?, ?, ?, 0)
            """;

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(query)) {

            preparedStatement.setString(1, album.getName());
            preparedStatement.setInt(2, album.getYear());
            preparedStatement.setInt(3, album.getArtistId());

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error saving album: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Album album) {

        String query = """
            UPDATE albums
            SET name = ?, year = ?, artist_id = ?
            WHERE id = ? AND is_archived = 0
            """;

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(query)) {

            preparedStatement.setString(1, album.getName());
            preparedStatement.setInt(2, album.getYear());
            preparedStatement.setInt(3, album.getArtistId());
            preparedStatement.setInt(4, album.getId());

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating album: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {

        String query = "DELETE FROM albums WHERE id = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(query)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting album: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {

        String query = """
            UPDATE albums
            SET is_archived = 1
            WHERE id = ? AND is_archived = 0
            """;

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(query)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error archiving album: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean restoreById(int id) {

        String query = """
            UPDATE albums
            SET is_archived = 0
            WHERE id = ? AND is_archived = 1
            """;

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(query)) {

            preparedStatement.setInt(1, id);

            return preparedStatement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error restoring album: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Album> searchByName(String keyword) {

        String query = """
            SELECT albums.*, artists.name AS artist_name
            FROM albums
            JOIN artists ON albums.artist_id = artists.id
            WHERE albums.name LIKE ?
            AND albums.is_archived = 0
            """;

        return getAlbums(query, "%" + keyword + "%");
    }

    @Override
    public Album findById(int id) {

        String query = """
            SELECT albums.*, artists.name AS artist_name
            FROM albums
            JOIN artists ON albums.artist_id = artists.id
            WHERE albums.id = ?
            """;

        try (Connection connection = dbConnection.connect();
             PreparedStatement preparedStatement =
                     connection.prepareStatement(query)) {

            preparedStatement.setInt(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {

                    return new Album(
                            resultSet.getInt("id"),
                            resultSet.getString("name"),
                            resultSet.getInt("year"),
                            resultSet.getInt("artist_id"),
                            resultSet.getString("artist_name"),
                            resultSet.getBoolean("is_archived")
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("Error finding album: " + e.getMessage());
        }

        return null;
    }
}
