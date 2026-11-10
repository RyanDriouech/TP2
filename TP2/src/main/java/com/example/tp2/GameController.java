package com.example.tp2;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

import java.util.ArrayList;

import static com.example.tp2.MainJavaFX.*;

public class GameController {
    private final ArrayList<GameObject> OBJECTS = new ArrayList<>();
    private final ArrayList<GameObject> TEMP_OBJ = new ArrayList<>();
    private final ArrayList<GameObject> TRASH_LIST = new ArrayList<>();
    private final double LIMIT_LINE_X = SCREEN_WIDTH / 4;
    private MainJavaFX vue;
    private Joueur joueur;

    public int currentLevel = 1;

    public Type.Projectiles currentProjectileType = Type.Projectiles.EtoileDeMer;

    public boolean debugging = false;

    public GameController(MainJavaFX vue) {
        this.init();
        this.vue = vue;
    }

    void init() {
        this.joueur = new Joueur(this, LIMIT_LINE_X);
        OBJECTS.add(this.joueur);
        OBJECTS.add(new Enemy(currentLevel));
    }

    Joueur getJoueur() {
        return joueur;
    }

    Type.Projectiles getCurrentProjectileType() {return currentProjectileType;}

    void addObject(GameObject object) {
        TEMP_OBJ.add(object);
    }

    void nextTick(double deltaTime, GraphicsContext graphicsContext) {
        for (GameObject object : OBJECTS) {
            object.updatePhysics(deltaTime);
            checkCollisions(object);

            if (debugging) {
                object.debugDraw(graphicsContext);
            } else {
                object.draw(graphicsContext);
            }
        }

        if (!TEMP_OBJ.isEmpty()) {
            OBJECTS.addAll(TEMP_OBJ);
            TEMP_OBJ.clear();
        }

        if (!TRASH_LIST.isEmpty()) {
            OBJECTS.removeAll(TRASH_LIST);
            TRASH_LIST.clear();
        }

        if (debugging) {
            graphicsContext.setFill(Color.RED);
            graphicsContext.fillRect(LIMIT_LINE_X, 0, 5, SCREEN_HEIGHT);
        }
    }

    public void checkCollisions(GameObject object) {
        if (!(object instanceof Enemy)) return;

        for (GameObject otherObject : OBJECTS) {
            if (object == otherObject) continue;

            var isColliding = object.checkCollisions(otherObject);

            if (!isColliding) continue;

            if (otherObject instanceof Projectile) {
                TRASH_LIST.add(object);
            } else {
                joueur.takeDamage(((Enemy) object).getDAMAGE());
            }
        }
    }

    public void inputController() {
        if (Input.isKeyPressed(KeyCode.X)) {//D
            debugging = !debugging;
        }
        if (Input.isKeyPressed(KeyCode.Q)) {
            currentProjectileType = Type.Projectiles.EtoileDeMer;
        }
        if (Input.isKeyPressed(KeyCode.F)) {//W
            currentProjectileType = Type.Projectiles.TrioHippocampes;
        }
        if (Input.isKeyPressed(KeyCode.E)) {
            currentProjectileType = Type.Projectiles.BoiteSardines;
        }
        if (Input.isKeyPressed(KeyCode.R)) {
            joueur.setHealthPoints(100);
        }
        if (Input.isKeyPressed(KeyCode.T)) {
            currentLevel++;
        }
        if (Input.isKeyPressed(KeyCode.BACK_SPACE)) {
            joueur.takeDamage(25);
            System.out.println(joueur.getPercentageHealth());
        }
    }

    public void nextLevel(GraphicsContext context) {
        context.setFill(Color.WHITE);
        context.fillText("LEVEL " + currentLevel, SCREEN_WIDTH / 2, SCREEN_HEIGHT / 2);
    }
}
