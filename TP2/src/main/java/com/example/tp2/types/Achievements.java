package com.example.tp2.types;

import com.example.tp2.ResourcesManager;
import com.example.tp2.SavingSystemManager;
import javafx.scene.image.Image;

public enum Achievements {
    NEW_HORIZONS,
    FLEE_MASTER,
    SHARK_HUNTER,
    SUBMARINE_DESTROYER;

    public boolean isObtained = false;

    public static String[] names = {
            "New Horizons",         //Finish the first level
            "Flee Master",          //Finish a level where there was a shark
            "Shark Hunter",         //Kill a shark
            "Submarine Destroyer"   //Destroy a uboat
    };

    public static Image[] images = {
            ResourcesManager.getImageFromPackage("/decor/decor2.png"),
            ResourcesManager.getImageFromPackage("/enemies/shark.png"),
            ResourcesManager.getImageFromPackage("/enemies/shark.png"),
            ResourcesManager.getImageFromPackage("/enemies/uboat.png"),
    };

    public String getName() {
        return names[this.ordinal()];
    }

    public Image getImage() {
        return images[this.ordinal()];
    }

    public static String toJson() {
        String string = "";
        for (Achievements achievement: Achievements.values()) {
            if (achievement.isObtained) {
                string += "1";
            } else {
                string += "0";
            }
        }
        return string;
    }

    public void setObtained(boolean obtained) {
        this.isObtained = obtained;
    }
}
