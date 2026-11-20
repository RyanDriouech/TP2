package com.example.tp2;

import com.example.tp2.GameObjects.*;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

import java.util.ArrayList;
import java.util.Random;

import static com.example.tp2.MainJavaFX.*;

public class GameController {
    private double limitLineX = SCREEN_WIDTH / 5;
    private final double START_LEVEL_TIME_PERIOD = 4;
    private final double END_LEVEL_TIME_PERIOD = 3;
    private final ArrayList<GameObject> OBJECTS = new ArrayList<>();
    private final ArrayList<GameObject> TEMP_OBJ = new ArrayList<>();
    private final ArrayList<GameObject> TRASH_LIST = new ArrayList<>();
    private final ArrayList<Enemy> ENEMIES = new ArrayList<>();
    private MainJavaFX vue;
    private Camera camera;
    private Joueur joueur;
    private Baril baril;
    private double lastEnemySpawn = 0;
    private double enemyCooldown;

    public int currentLevel = 1;
    private double time = 0;
    public double timeSinceGameOver = -1;

    private Type.Projectiles currentProjectileType = Type.Projectiles.EtoileDeMer;

    private boolean debugging = false;
    private boolean showingForces = false;
    private boolean gameOver = false;

    public GameController(MainJavaFX vue) {
        this.init();
        this.vue = vue;
    }

    public void init() {
        this.camera = new Camera(this);
        this.joueur = new Joueur(this);
        this.baril = new Baril();
        updateSpawnCooldown();
        OBJECTS.add(this.joueur);
        OBJECTS.add(this.baril);
    }

    public int getNbFish() {
        int nbPoissons = 0;
        for (GameObject object : OBJECTS) {
            if (object instanceof Enemy) {
                nbPoissons++;
            }
        }
        return nbPoissons;
    }

    public int getNbProjectiles() {
        int nbProjectiles = 0;
        for (GameObject object : OBJECTS) {
            if (object instanceof Projectile) {
                nbProjectiles++;
            }
        }
        return nbProjectiles;
    }

    public Camera getCamera() {
        return camera;
    }

    public Joueur getJoueur() {
        return joueur;
    }

    public Baril getBaril() {
        return baril;
    }

    public Type.Projectiles getCurrentProjectileType() {
        return currentProjectileType;
    }

    public void addObject(GameObject object) {
        TEMP_OBJ.add(object);
    }

    public void refreshCamera() {
        vue.refreshCamera(camera.getX(), camera.getY());
    }

    public void reset(int level) {
        camera.reset();
        joueur.reset();
        baril.init();
        timeSinceGameOver = gameOver ? timeSinceGameOver - time : -1;
        time = 0;
        lastEnemySpawn = 0;
        OBJECTS.removeAll(ENEMIES);
        ENEMIES.clear();
        currentLevel = level;
        if (level == 1) {
            gameOver = false;
            joueur.setHealthPoints(joueur.MAX_HEALTH);
        }
    }

    public void nextLevel() {
        reset(currentLevel + 1);
        updateSpawnCooldown();
        System.out.println("x : " + this.baril.getPosition().getX() + ", y : " + this.baril.getPosition().getY());
        //vue.loadNewScreen(Type.Plan.GAMEPLAY);
        vue.loadGameplay();
    }

    private void updateSpawnCooldown() {
        enemyCooldown = 0.75 + 1 / Math.sqrt(currentLevel);
    }

    public void nextTick(double deltaTime, GraphicsContext graphicsContext) {
        time += deltaTime;
        for (GameObject object : OBJECTS) {
            if (!(object instanceof Baril)) {
                object.updatePhysics(deltaTime);
                checkCollisions(object);
                flagForDespawn(object);
            } else {
                object.updatePhysics(time);
            }

            if (debugging) {
                object.debugDraw(graphicsContext);
            } else {
                object.draw(graphicsContext);
            }
        }
        //System.out.println(OBJECTS.contains(this.baril));

        if (joueur.crossFinishLine()) {
            nextLevel();
        }

        if (debugging) {
            vue.debugDraw();
        }

        if (gameOver) {
            vue.loadGameOver();
            if (time > timeSinceGameOver + END_LEVEL_TIME_PERIOD) {
                vue.loadNewScreen(Type.Plan.ACCUEIL);
            }
        }

        if (time > START_LEVEL_TIME_PERIOD && time > lastEnemySpawn + enemyCooldown) {
            spawnEnemies();
            lastEnemySpawn = time;
        }

        if (!TEMP_OBJ.isEmpty()) {
            OBJECTS.addAll(TEMP_OBJ);
            TEMP_OBJ.clear();
        }

        if (!TRASH_LIST.isEmpty()) {
            OBJECTS.removeAll(TRASH_LIST);
            TRASH_LIST.clear();
        }

        if (showingForces) {
            var closestVisiblePoint = Math.ceil(camera.getX() / 50) * 50;
            var furthestVisiblePoint = Math.ceil((camera.getX() + SCREEN_WIDTH) / 50) * 50;
            for (double x = closestVisiblePoint; x < furthestVisiblePoint; x += 50) {
                for (double y = 0; y < LEVEL_HEIGHT; y += 50) {
                    var positionMonde = new Point2D(x, y);
                    Point2D force = getElectricalField(positionMonde);
                    UtilitairesDessins.dessinerVecteurForce(
                            positionMonde,
                            force,
                            graphicsContext
                    );
                }
            }
        }

        if (time < START_LEVEL_TIME_PERIOD) {
            vue.loadLevel(currentLevel);
        }
    }

    public void checkCollisions(GameObject object) {
        for (GameObject otherObject : OBJECTS) {
            if (object == otherObject) {
                continue;
            }

            if (!object.checkCollisions(otherObject)) {
                continue;
            }

            if (object instanceof Enemy enemy) {
                if (otherObject instanceof Projectile) {
                    if (!(otherObject instanceof Hamecon hamecon)) {
                        ENEMIES.remove(enemy);
                        TRASH_LIST.add(enemy);
                    } else {
                        hamecon.hookFish();
                        enemy.gettingHooked(hamecon.getPosition());
                    }
                } else if (otherObject instanceof Joueur) {
                    joueur.takeDamage(enemy.getDAMAGE());
                }
            }

            if (object instanceof Joueur && otherObject instanceof Baril baril && !baril.checkIfOpen()) {
                currentProjectileType = baril.ouvrir(currentProjectileType);
            }
        }
    }

    public Point2D getElectricalField(Point2D objectPos) {
        var coulombConst = 200;
        Point2D res = new Point2D(0, 0);

        for (Enemy enemy : ENEMIES) {
            var enemyPos = enemy.getPosition().add(enemy.getTaille().multiply(0.5));
            var charge = enemy.getCHARGE();
            var difference = objectPos.subtract(enemyPos);
            var dist = Math.max(difference.magnitude(), 1);

            var moduleField = coulombConst * charge / Math.pow(dist, 2);
            var electricalField = difference.normalize().multiply(moduleField);
            res = new Point2D(res.getX() + electricalField.getX(), res.getY() + electricalField.getY());
        }

        return res;
    }

    public double getLimitLineX() {
        return this.limitLineX;
    }

    private void flagForDespawn(GameObject object) {
        if (
                object.getPosition().getX() + object.getTaille().getX() < camera.getX() ||
                object.getPosition().getX() > camera.getX() + SCREEN_WIDTH
        ) {
            TRASH_LIST.add(object);
            if (object instanceof Enemy enemy) {
                ENEMIES.remove(enemy);
            }
        }
    }

    public void spawnProjectile(Point2D projectileSpawn) {
        addObject(Type.Projectiles.getProjectile(currentProjectileType, projectileSpawn, this));
    }

    private void spawnEnemies() {
        var rng = new Random();
        var numEnemies = rng.nextInt(1, 6);

        for (int i = 0; i < numEnemies; i++) {
            var enemy = new Enemy(currentLevel, camera.getX());
            addObject(enemy);
            ENEMIES.add(enemy);
        }
    }

    public void sendGameOver() {
        if (!gameOver) {
            timeSinceGameOver = time;
        }
        gameOver = true;
    }

    public void inputController() {
        if (Input.isKeyPressed(KeyCode.X)) {//D
            debugging = !debugging;
        }
        if (Input.isKeyPressed(KeyCode.Q)) {
            currentProjectileType = Type.Projectiles.EtoileDeMer;
        }
        if (Input.isKeyPressed(KeyCode.G)) {//W
            currentProjectileType = Type.Projectiles.TrioHippocampes;
        }
        if (Input.isKeyPressed(KeyCode.E)) {
            currentProjectileType = Type.Projectiles.BoiteSardines;
        }
        if (Input.isKeyPressed(KeyCode.EQUALS)) {
            currentProjectileType = Type.Projectiles.Hamecon;
        }
        if (Input.isKeyPressed(KeyCode.R)) {
            joueur.setHealthPoints(joueur.MAX_HEALTH);
        }
        if (Input.isKeyPressed(KeyCode.T)) {
            nextLevel();
        }
        if (Input.isKeyPressed(KeyCode.Y)) {
            camera.adjustPositionX(6000 - camera.getX());
            joueur.setPosition(new Point2D(6000, 250));
        }
        if (Input.isKeyPressed(KeyCode.BACK_SPACE)) {
            joueur.takeDamage(25);
            System.out.println(joueur.getPercentageHealth());
        }
        if (Input.isKeyPressed(KeyCode.F)) {
            showingForces = !showingForces;
        }
    }
}
