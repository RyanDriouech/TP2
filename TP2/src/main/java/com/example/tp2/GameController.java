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

    public GAME.PROJECTILES currentProjectileType = GAME.PROJECTILES.EtoileDeMer;

    public boolean debugging = false;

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
        for (GameObject object : OBJECTS) {
            object.update(deltaTime, graphicsContext);
        }

        if (!TEMP_OBJ.isEmpty()) {
            OBJECTS.addAll(TEMP_OBJ);
            TEMP_OBJ.clear();
        }

        if (debugging) {
            graphicsContext.setFill(Color.RED);
            graphicsContext.fillRect(WIDTH / 5, 0, 10, HEIGHT);
        }
    }


    public void inputController() {
        if (Input.isKeyPressed(KeyCode.X)) {//D
            debugging = !debugging;
        }
        if (Input.isKeyPressed(KeyCode.Q)) {
            currentProjectileType = GAME.PROJECTILES.EtoileDeMer;
        }
        if (Input.isKeyPressed(KeyCode.F)) {//W
            currentProjectileType = GAME.PROJECTILES.TrioHippocampes;
        }
        if (Input.isKeyPressed(KeyCode.E)) {
            currentProjectileType = GAME.PROJECTILES.BoiteSardines;
        }
        if (Input.isKeyPressed(KeyCode.R)) {
            joueur.setHealthPoints(100);
        }
        if (Input.isKeyPressed(KeyCode.T)) {
            currentLevel++;
        }
    }

    public void nextLevel(GraphicsContext context) {
        context.setFill(Color.WHITE);
        context.fillText("LEVEL " + currentLevel, WIDTH / 2, HEIGHT / 2);
    }
}
