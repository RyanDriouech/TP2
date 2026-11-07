package com.example.tp2;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

import java.util.ArrayList;

import static com.example.tp2.MainJavaFX.*;

public class GameController {
    private final ArrayList<GameObject> OBJECTS = new ArrayList<>();
    private final ArrayList<GameObject> TEMP_OBJ = new ArrayList<>();
    private Joueur joueur;

    public int currentLevel = 1;
    public enum projectileType {EtoileDeMer, TrioHippocampes, BoiteSardines}
    public projectileType currentProjectileType = projectileType.EtoileDeMer;

    public GameController() {
        this.init();
    }

    void init() {
        this.joueur = new Joueur(this);
        OBJECTS.add(this.joueur);
    }

    void addObject(GameObject object) {
        TEMP_OBJ.add(object);
    }

    void nextTick(double deltaTime, GraphicsContext graphicsContext) {
        inputController();
        for (GameObject object : OBJECTS) {
            object.update(deltaTime, graphicsContext);
        }
        OBJECTS.addAll(TEMP_OBJ);
        TEMP_OBJ.clear();
    }

    public void inputController() {
        if (Input.isKeyPressed(KeyCode.Q)) {
            currentProjectileType = projectileType.EtoileDeMer;
        }
        if (Input.isKeyPressed(KeyCode.W)) {
            currentProjectileType = projectileType.TrioHippocampes;
        }
        if (Input.isKeyPressed(KeyCode.E)) {
            currentProjectileType = projectileType.BoiteSardines;
        }
        if (Input.isKeyPressed(KeyCode.R)) {
            joueur.setHealthPoints(100);
        }
        if (Input.isKeyPressed(KeyCode.T)) {
            currentLevel++;
        }
    }

    public void nextLevel(GraphicsContext context) {
        context.setFill(Color.RED);
        context.fillText("LEVEL " + currentLevel, WIDTH / 2, HEIGHT / 2);
    }
}
