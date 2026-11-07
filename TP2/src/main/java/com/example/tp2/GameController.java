package com.example.tp2;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

import java.util.ArrayList;

import static com.example.tp2.MainJavaFX.*;

public class GameController {
    private final ArrayList<GameObject> OBJECTS = new ArrayList<>();
    private final ArrayList<GameObject> TEMP_OBJ = new ArrayList<>();

    public int currentLevel = 1;
    public enum projectileType {EtoileDeMer, TrioHippocampes, BoiteSardines}
    public projectileType currentProjectileType = projectileType.EtoileDeMer;

    public boolean debugging = false;

    public GameController() {
        this.init();
    }

    public void inputController() {
        if (Input.isKeyPressed(KeyCode.X)) {//D
            debugging = !debugging;
        }
        if (Input.isKeyPressed(KeyCode.Q)) {
            currentProjectileType = projectileType.EtoileDeMer;
        }
        if (Input.isKeyPressed(KeyCode.F)) {//W
            currentProjectileType = projectileType.TrioHippocampes;
        }
        if (Input.isKeyPressed(KeyCode.E)) {
            currentProjectileType = projectileType.BoiteSardines;
        }
        if (Input.isKeyPressed(KeyCode.R)) {
            ((Joueur) OBJECTS.getFirst()).setHealthpoints(100);
        }
        if (Input.isKeyPressed(KeyCode.T)) {
            currentLevel++;
        }
    }

    void init() {
        OBJECTS.add(new Joueur(this));
    }

    void addObject(GameObject object) {
        TEMP_OBJ.add(object);
    }

    void nextTick(double deltaTime, GraphicsContext graphicsContext, Plan plan) {
        if (plan == Plan.GAMEPLAY) {
            for (GameObject object : OBJECTS) {
                object.update(deltaTime);
                object.draw(graphicsContext);
            }
            for (GameObject object : TEMP_OBJ) {
                object.update(deltaTime);
                object.draw(graphicsContext);
            }
            if (debugging) {
                graphicsContext.setFill(Color.RED);
                graphicsContext.fillRect(WIDTH/5, 0, 10, HEIGHT);
            }
        }
    }

    public void nextLevel(GraphicsContext gc) {
        gc.setFill(Color.WHITE);
        gc.fillText("LEVEL "+currentLevel, WIDTH/2, HEIGHT/2);
    }
}
