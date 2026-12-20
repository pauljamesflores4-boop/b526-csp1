
package com.joysistvi.recordingapp.model;

public class Playlist {

    private int id;
    private String name;
    private int userId;
    private boolean archived;

    // Default constructor
    public Playlist() {
    }

    // Constructor with all fields
    public Playlist(int id, String name, int userId, boolean archived) {
        this.id = id;
        this.name = name;
        this.userId = userId;
        this.archived = archived;
    }

    // Constructor for creating a new playlist
    public Playlist(String name, int userId) {
        this.name = name;
        this.userId = userId;
        this.archived = false;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public boolean getArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    @Override
    public String toString() {
        return "Playlist{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", userId=" + userId +
                ", archived=" + archived +
                '}';
    }
}
