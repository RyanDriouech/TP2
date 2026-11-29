package com.example.tp2;

import com.google.gson.Gson;

import javafx.scene.image.Image;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class SavingSystemManager {
    public static String[] achievements = {
            "New Horizons", //Finish the first level
            "Flee Master", //Finish a level where there was a shark
            "Shark Hunter", //Kill a shark
            "Submarine Destroyer" //Destroy a uboat
    };

    public static Image[] achievementImages = {
            ResourcesManager.getImageFromPackage("/decor/decor2.png"),
            new Image("shark.png"),
            new Image("shark.png"),
            new Image("uboat.png"),
    };

    public static boolean[] achievementObtained = new boolean[achievements.length];

    public static int maxWave;

    public static Gson gson = new Gson();

    public static String getAchievementObtained() {
        String string = "";
        for (int i = 0; i < achievementObtained.length; i++) {
            if (achievementObtained[i]) {
                string += "1";
            } else {
                string += "0";
            }
        }
        return string;
    }

    public static void saveData() {
        Path savePath = Path.of("src/main/resources/save.json");
        try (var writer = new OutputStreamWriter(Files.newOutputStream(savePath))) {
            SaveData saveData =
                    new SaveData(
                            maxWave,
                            new Achievement(getAchievementObtained())
                    );
            gson.toJson(saveData, writer);
        } catch (Exception e) {
            System.out.println("The writing of badges has been interrupted, cause : " + e.getMessage());
        }
    }

    public static void loadData() {
        try (Reader reader = new InputStreamReader(ResourcesManager.getInputStream("/save.json"))) {
            SaveData saveData = gson.fromJson(reader, SaveData.class);
            maxWave = saveData.maxWave;
            String achievementList = saveData.achievement.achievementList;
            for (int i = 0; i < achievementList.length(); i++) {
                if (achievementList.charAt(i) == '1') {
                    achievementObtained[i] = true;
                }
            }
        } catch (Exception e) {
            System.out.println("The lecture of badges has been interrupted, cause : " + e.getMessage());
        }
    }

    public static class SaveData implements Serializable {
        public int maxWave;
        public Achievement achievement;

        public SaveData(int maxWave, Achievement achievement) {
            this.maxWave = maxWave;
            this.achievement = achievement;
        }
    }

    public static class Achievement implements Serializable {
        public String achievementList;

        public Achievement(String achievementList) {
            this.achievementList = achievementList;
        }
    }
}
