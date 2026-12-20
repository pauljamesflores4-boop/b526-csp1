package com.joysistvi.recordingapp;

import com.joysistvi.recordingapp.cliview.AlbumView;
import com.joysistvi.recordingapp.cliview.ArtistView;
import com.joysistvi.recordingapp.cliview.SongView;
import com.joysistvi.recordingapp.cliview.UserView;
import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.repository.*;
import com.joysistvi.recordingapp.service.*;

import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DbConnection db = new DbConnection();

        ArtistRepository artistRepository = new ArtistRepositoryImpl(db);
        ArtistService artistService = new ArtistServiceImpl(artistRepository);
        ArtistView artistView = new ArtistView(artistService, scanner);


        AlbumRepository albumRepository = new AlbumRepositoryImpl(db);
        AlbumService albumService = new AlbumServiceImpl(albumRepository);
        AlbumView albumView = new AlbumView(albumService, scanner);

        SongRepository songRepository = new SongRepositoryImpl(db);
        SongService songService = new SongServiceImpl(songRepository);
        SongView songView = new SongView(songService, scanner);

        UserRepository userRepository = new UserRepositoryImpl(db);
        UserService userService = new UserServiceImpl(userRepository);
        UserView userView = new UserView(userService, scanner);
    }

    public void run() {

    }

}




