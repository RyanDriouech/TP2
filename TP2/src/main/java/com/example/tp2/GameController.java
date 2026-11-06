package com.example.tp2;

import javafx.scene.canvas.GraphicsContext;

import java.util.ArrayList;

public class GameController {
    private final ArrayList<GameObject> OBJECTS = new ArrayList<>();
    private final ArrayList<GameObject> TEMP_OBJ = new ArrayList<>();

    public GameController() {
        this.init();
    }

    void init() {
        OBJECTS.add(new Fish(this));
    }

    void addObject(GameObject object) {
        TEMP_OBJ.add(object);
    }

    void nextTick(double deltaTime, GraphicsContext graphicsContext, String plan) {
        switch (plan) {
            case "menu":
                break;
            case "plan":
                for (GameObject object : OBJECTS) {
                    object.update(deltaTime);
                    object.draw(graphicsContext);
                }
                OBJECTS.addAll(TEMP_OBJ);
                break;
        }
    }
}
