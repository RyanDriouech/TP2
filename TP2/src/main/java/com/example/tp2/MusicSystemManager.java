package com.example.tp2;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.File;
import java.nio.file.Path;

public class MusicSystemManager {
    private MediaPlayer mediaPlayer;
    private double volume = 1;

    public double getVolume() {
        return volume * 100;
    }

    public void play(String resourceName) {
       if (mediaPlayer != null) {
           mediaPlayer.stop();
       }
       Path filePath = Path.of("src/main/resources"+resourceName);
        try {
            Media media = new Media(filePath.toUri().toString());
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.play();
            setVolume(volume);
        } catch (Exception e) {
            System.out.println("The listening of the music has been interrupted, cause : " + e.getMessage());
        }
   }

   public void setVolume(double volume) {
       this.volume = volume;
       mediaPlayer.setVolume(volume);
   }
}
