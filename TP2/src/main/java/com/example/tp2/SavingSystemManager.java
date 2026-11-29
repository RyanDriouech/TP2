package com.example.tp2;

import com.example.tp2.types.Achievements;
import com.google.gson.Gson;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class SavingSystemManager {
    public static int maxWave;

    public static Gson gson = new Gson();

    public static void saveData() {
        Path savePath = Path.of("src/main/resources/save.json");
        try (var writer = new OutputStreamWriter(Files.newOutputStream(savePath))) {
            SaveData saveData =
                    new SaveData(
                            maxWave,
                            Achievements.toJson()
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
            String achievementList = saveData.achievementList;
            for (int i = 0; i < achievementList.length(); i++) {
                if (achievementList.charAt(i) == '1') {
                    Achievements.values()[i].setObtained(true);
                }
            }
        } catch (Exception e) {
            System.out.println("The lecture of badges has been interrupted, cause : " + e.getMessage());
        }
    }

    public static class SaveData implements Serializable {
        public int maxWave;
        public String achievementList;

        public SaveData(int maxWave, String achievementList) {
            this.maxWave = maxWave;
            this.achievementList = achievementList;
        }
    }
}
