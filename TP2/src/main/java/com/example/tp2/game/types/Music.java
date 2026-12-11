package com.example.tp2.game.types;

public enum Music {
    MENUS("Hall_of_the_Mountain_King.mp3"),
    BOSS("Boss.mp3"),
    GAMEPLAY(null);

    private String musicFilePath;

    public String getPath() {
        return "/audios/musics/"+musicFilePath;
    }

    Music(String musicFilePath) {
        this.musicFilePath = musicFilePath;
    }
}
