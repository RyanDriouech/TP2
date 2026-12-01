package com.example.tp2;

import com.example.tp2.types.Achievements;
import com.example.tp2.types.Keybinds;
import com.example.tp2.types.Skins;
import com.google.gson.Gson;
import javafx.scene.input.KeyCode;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class SavingSystemManager {
    public Gson gson = new Gson();

    public void saveData(SaveData saveData) {
        Path savePath = Path.of("src/main/resources/save.json");
        try (var writer = new OutputStreamWriter(Files.newOutputStream(savePath))) {
            gson.toJson(saveData, writer);
        } catch (Exception e) {
            System.out.println("The writing of badges has been interrupted, cause : " + e.getMessage());
        }
    }

    public SaveData loadData() {
        try (Reader reader = new InputStreamReader(ResourcesManager.getInputStream("/save.json"))) {
            SaveData saveData = gson.fromJson(reader, SaveData.class);
            return saveData;
        } catch (Exception e) {
            System.out.println("The lecture of badges has been interrupted, cause : " + e.getMessage());
            return null;
        }
    }

    public static class SaveData implements Serializable {
        public Skins skin;
        public int maxLevel;
        public String achievementList;
        public KeyCode[] keybinds;

        public SaveData(Skins skin, int maxWave, String achievementList, Keybinds[] keybinds) {
            this.skin = skin;
            this.maxLevel = maxWave;
            this.achievementList = achievementList;
            this.keybinds = new KeyCode[keybinds.length];
            for (int i = 0; i < keybinds.length; i++) {
                this.keybinds[i] = keybinds[i].getCode();
            }
        }
    }
}
