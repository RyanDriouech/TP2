package com.example.tp2;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.File;
import java.nio.file.Path;

public class MusicSystemManager {
    public static MediaPlayer mediaPlayer;
    public static double volume;

   public static void play(String resourceName) {
       Path filePath = Path.of("src/main/resources"+resourceName);
        try {
            Media media = new Media(filePath.toUri().toString());
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.play();
            System.out.println("is playing "+resourceName);
        } catch (Exception e) {
            System.out.println("The listening of the music has been interrupted, cause : " + e.getMessage());
        }
   }

   public static void setVolume(double volume) {
       mediaPlayer.setVolume(volume);
   }

   public static void getStatus() {
       System.out.println(mediaPlayer.getStatus());
   }
}
