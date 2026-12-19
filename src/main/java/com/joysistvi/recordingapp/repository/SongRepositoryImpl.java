
package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.Song;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SongRepositoryImpl implements SongRepository {

    private final DbConnection dbConnection;

    public SongRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    private List<Song> getSongs(String query, String parameter) {
        List<Song> songs = new ArrayList<>();

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            if (parameter != null) {
                prep.setString(1, parameter);
            }

            try (ResultSet rs = prep.executeQuery()) {
                while (rs.next()) {
                    Song song = new Song(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("genre"),
                            rs.getString("length"),
                            rs.getInt("album_id"),
                            rs.getString("album_name"),
                            rs.getBoolean("is_archived")
                    );

                    songs.add(song);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving songs: " + e.getMessage());
        }

        return songs;
    }

    @Override
    public List<Song> findAllActive() {
        String query =
                "SELECT songs.*, albums.name AS album_name " +
                        "FROM songs " +
                        "JOIN albums ON songs.album_id = albums.id " +
                        "WHERE songs.is_archived = 0";

        return getSongs(query, null);
    }

    @Override
    public List<Song> findAllArchived() {
        String query =
                "SELECT songs.*, albums.name AS album_name " +
                        "FROM songs " +
                        "JOIN albums ON songs.album_id = albums.id " +
                        "WHERE songs.is_archived = 1";

        return getSongs(query, null);
    }

    @Override
    public boolean save(Song song) {
        String query =
                "INSERT INTO songs (title, genre, length, album_id, is_archived) " +
                        "VALUES (?, ?, ?, ?, 0)";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, song.getTitle());
            prep.setString(2, song.getGenre());
            prep.setString(3, song.getLength());
            prep.setInt(4, song.getAlbumId());

            return prep.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error saving song: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Song song) {
        String query =
                "UPDATE songs SET title = ?, genre = ?, length = ?, album_id = ? " +
                        "WHERE id = ? AND is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setString(1, song.getTitle());
            prep.setString(2, song.getGenre());
            prep.setString(3, song.getLength());
            prep.setInt(4, song.getAlbumId());
            prep.setInt(5, song.getId());

            return prep.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating song: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String query = "DELETE FROM songs WHERE id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);

            return prep.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting song: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        String query =
                "UPDATE songs SET is_archived = 1 " +
                        "WHERE id = ? AND is_archived = 0";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);

            return prep.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error archiving song: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean restoreById(int id) {
        String query =
                "UPDATE songs SET is_archived = 0 " +
                        "WHERE id = ? AND is_archived = 1";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);

            return prep.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error restoring song: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Song> searchByTitle(String keyword) {
        String query =
                "SELECT songs.*, albums.name AS album_name " +
                        "FROM songs " +
                        "JOIN albums ON songs.album_id = albums.id " +
                        "WHERE songs.title LIKE ? AND songs.is_archived = 0";

        return getSongs(query, "%" + keyword + "%");
    }

    @Override
    public Song findById(int id) {
        String query =
                "SELECT songs.*, albums.name AS album_name " +
                        "FROM songs " +
                        "JOIN albums ON songs.album_id = albums.id " +
                        "WHERE songs.id = ?";

        try (Connection conn = dbConnection.connect();
             PreparedStatement prep = conn.prepareStatement(query)) {

            prep.setInt(1, id);

            try (ResultSet rs = prep.executeQuery()) {
                if (rs.next()) {
                    return new Song(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("genre"),
                            rs.getString("length"),
                            rs.getInt("album_id"),
                            rs.getString("album_name"),
                            rs.getBoolean("is_archived")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding song: " + e.getMessage());
        }

        return null;
    }
}
