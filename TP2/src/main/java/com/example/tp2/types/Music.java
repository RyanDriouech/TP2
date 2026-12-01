package com.example.tp2.types;

public enum Music {
    MENUS("/audios/Hall_of_the_Mountain_King.mp3"),
    BOSS("/audios/Boss.mp3"),
    GAMEPLAY(null);

    public String musicFilePath;

    public String getPath() {
        return musicFilePath;
    }

    Music(String musicFilePath) {
        this.musicFilePath = musicFilePath;
    }
}
