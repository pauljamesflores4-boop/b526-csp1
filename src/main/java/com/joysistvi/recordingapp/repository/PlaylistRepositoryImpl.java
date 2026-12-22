
package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlaylistRepositoryImpl implements PlaylistRepository {

    private final DbConnection dbConnection;

    public PlaylistRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Playlist> findAllActive() {
        List<Playlist> playlists = new ArrayList<>();

        String sql = "SELECT id, name, user_id, is_archived " +
                "FROM playlists WHERE is_archived = 0 ORDER BY id ASC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                playlists.add(mapResultSet(resultSet));
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving active playlists: " + e.getMessage());
        }

        return playlists;
    }

    @Override
    public List<Playlist> findAllArchived() {
        List<Playlist> playlists = new ArrayList<>();

        String sql = "SELECT id, name, user_id, is_archived " +
                "FROM playlists WHERE is_archived = 1 ORDER BY id ASC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                playlists.add(mapResultSet(resultSet));
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving archived playlists: " + e.getMessage());
        }

        return playlists;
    }

    @Override
    public boolean save(Playlist playlist) {
        String sql = "INSERT INTO playlists (name, user_id, is_archived) " +
                "VALUES (?, ?, ?)";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, playlist.getName());
            statement.setInt(2, playlist.getUserId());
            statement.setBoolean(3, playlist.getArchived());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error saving playlist: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Playlist playlist) {
        String sql = "UPDATE playlists SET name = ?, user_id = ? WHERE id = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, playlist.getName());
            statement.setInt(2, playlist.getUserId());
            statement.setInt(3, playlist.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating playlist: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM playlists WHERE id = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting playlist: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        String sql = "UPDATE playlists SET is_archived = 1 WHERE id = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error archiving playlist: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean restoreById(int id) {
        String sql = "UPDATE playlists SET is_archived = 0 WHERE id = ?";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error restoring playlist: " + e.getMessage());
            return false;
        }
    }


    @Override
    public List<Playlist> searchByName(String keyword) {
        List<Playlist> playlists = new ArrayList<>();

        String sql = "SELECT id, name, user_id, is_archived " +
                "FROM playlists " +
                "WHERE name LIKE ? AND is_archived = 0 ORDER BY id ASC";

        try (Connection connection = dbConnection.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + keyword + "%");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    playlists.add(mapResultSet(resultSet));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching playlists: " + e.getMessage());
        }

        return playlists;
    }

    @Override
    public List<Song> findSongByPlaylistId(int playlistId) {
        return List.of();
    }

    @Override
    public List<Playlist> findByUserId(int userId) {
        return List.of();
    }

    @Override
    public boolean addSongToPlaylist(int playlist, int songId) {
        return false;
    }

    @Override
    public boolean removeSongsFromPlaylist(int playlistId, int songId) {
        return false;
    }

    @Override
    public List<Song> findSongsByPlaylistId(int playlistId) {
        return List.of();
    }

    @Override
    public Playlist findById(int id) {
        return null;
    }

    private Playlist mapResultSet(ResultSet resultSet) throws SQLException {
        return new Playlist(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getInt("user_id"),
                resultSet.getBoolean("is_archived")
        );
    }
}
