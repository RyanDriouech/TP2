package com.example.tp2.game;

import com.example.tp2.game.GameObjects.*;
import com.example.tp2.game.GameObjects.Enemies.*;
import com.example.tp2.game.GameObjects.Projectiles.FishingNet;
import com.example.tp2.game.GameObjects.Projectiles.Projectile;
import com.example.tp2.game.types.*;
import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static com.example.tp2.game.MainJavaFX.*;

public class GameController {
    private double limitLineX = SCREEN_WIDTH / 5;
    private final double START_LEVEL_TIME_PERIOD = 4;
    private final double END_LEVEL_TIME_PERIOD = 3;
    private final ArrayList<GameObject> objects = new ArrayList<>();
    private final ArrayList<Enemy> enemies = new ArrayList<>();
    private final Set<KeyCode> currentlyPressedKeys = new HashSet<>();
    private transient Random rng = new Random();
    private transient MainJavaFX vue;
    private transient SavingSystemManager savingSystemManager;
    private transient MusicSystemManager musicSystemManager;
    private Camera camera;
    private transient Joueur joueur;
    private Baril baril;
    private SeaMine seaMine;
    private FishingNet fishingNet;
    private UBoat uBoat;
    private Requin requin;
    private double lastEnemySpawn = 0;
    private double enemyCooldown;

    private int currentLevel = 1;
    private int maxLevel; //obtained by the player
    private double time = 0;
    private double timeSinceGameOver = -1;

    private transient Projectiles currentProjectileType = Projectiles.EtoileDeMer;
    private transient Skins currentSkin = Skins.NONE;

    private boolean debugging = false;
    private boolean showingForces = false;
    private boolean showingPlayerForces = false;
    private boolean gameOver = false;
    private boolean bossSpawned = false;
    private boolean cameraLocked = false;

    public GameController(MainJavaFX vue) {
        this.vue = vue;
        this.savingSystemManager = new SavingSystemManager();
        this.musicSystemManager = new MusicSystemManager();
        musicSystemManager.play(Music.MENUS.getPath());
        loadSave();
    }

    public int getNbFish() {
        int nbPoissons = 0;
        for (GameObject object : objects) {
            if (object instanceof Enemy) {
                nbPoissons++;
            }
        }
        return nbPoissons;
    }

    public int getNbProjectiles() {
        int nbProjectiles = 0;
        for (GameObject object : objects) {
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

    public Projectiles getCurrentProjectileType() {
        return currentProjectileType;
    }

    public UBoat getuBoat(){
        if (uBoat == null) {
            return new UBoat(camera);
        }
        return uBoat;
    }

    public MusicSystemManager getMusicSystemManager() {
        return musicSystemManager;
    }

    public void setCurrentSkin(Skins currentSkin) {
        this.currentSkin = currentSkin;
    }

    public Skins getCurrentSkin() {
        return currentSkin;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public void addObject(GameObject object) {
        object.setController(this);
        objects.add(object);
        if (object instanceof Enemy enemy) {
            enemies.add(enemy);
        }
    }

    public void refreshCamera() {
        vue.refreshCamera(camera.getX(), camera.getY());
    }

    public void loadLevel() {
        disableCameraLock();

        bossSpawned = false;
        updateSpawnCooldown();

        camera.reset();
        joueur.reset();
        baril.reset();

        time = 0;
        lastEnemySpawn = 0;

        objects.clear();
        enemies.clear();

        addObject(joueur);
        addObject(baril);
        if (currentProjectileType == Projectiles.FishingNet) {
            fishingNet = new FishingNet(joueur.getPosition(), this, joueur);
            addObject(fishingNet);
        }

        if (currentLevel == 2) {
            getAchievement(Achievements.NEW_HORIZONS);
        }
        if (currentLevel == 6) {
            getAchievement(Achievements.FLEE_MASTER);
        }

        if (maxLevel < currentLevel) {
            maxLevel = currentLevel;
            saveData();
        }
    }

    public void startGame() {
        currentLevel = 1;
        gameOver = false;
        this.camera = new Camera(this);
        this.joueur = new Joueur();
        this.baril = new Baril();
        vue.client = new ClientController(joueur, currentProjectileType, currentSkin);
        loadLevel();
    }

    public void nextLevel() {
        currentLevel++;
        loadLevel();
    }

    private void updateSpawnCooldown() {
        enemyCooldown = 0.75 + 1 / Math.sqrt(currentLevel);
    }

    public void nextTick(double deltaTime, GraphicsContext graphicsContext) {
        for (GameObject object: objects) {
            object.setController(this);
        }

        time += deltaTime;

        currentlyPressedKeys.removeIf(keyCode -> !Input.getTouches().contains(keyCode));
        objects.removeIf(object -> object.isFlaggedForDespawn());
        enemies.removeIf(enemy -> enemy.isFlaggedForDespawn());

        for (int i = 0; i < objects.size(); i++) {
            var object = objects.get(i);
            object.updatePhysics(deltaTime);

            if (object instanceof Collidable collidable) {
                checkCollisions(collidable);
            }
            if (object instanceof Despawnable despawnable) {
                despawnable.checkForDespawn();
            }

            if (debugging) {
                object.debugDraw(graphicsContext);
            } else {
                object.draw(graphicsContext);
            }
        }

        spawnBoss();

        if (joueur.crossFinishLine() && !gameOver) {
            nextLevel();
            return;
        }

        if (debugging) {
            vue.debugDraw();
        }

        if (gameOver) {
            vue.loadGameOver();
            if (time > timeSinceGameOver + END_LEVEL_TIME_PERIOD) {
                vue.loadNewScreen(Plan.ACCUEIL);
                musicSystemManager.play(Music.MENUS.getPath());
            }
        }

        if (time > START_LEVEL_TIME_PERIOD && time > lastEnemySpawn + enemyCooldown && !bossSpawned) {
            spawnEnemies();
            lastEnemySpawn = time;
        }

        if (showingForces) {
            var closestVisiblePoint = Math.ceil(camera.getX() / 50) * 50;
            var furthestVisiblePoint = Math.ceil((camera.getX() + SCREEN_WIDTH) / 50) * 50;
            for (double x = closestVisiblePoint; x < furthestVisiblePoint; x += 50) {
                for (double y = 0; y < levelHeight; y += 50) {
                    var positionMonde = new Point2D(x, y);
                    Point2D force = showingPlayerForces ?
                            getPlayerElectricalField(positionMonde) :
                            getElectricalField(positionMonde);
                    UtilitairesDessins.dessinerVecteurForce(
                            positionMonde,
                            force,
                            graphicsContext
                    );
                }
            }
        }

        if (time < START_LEVEL_TIME_PERIOD && !gameOver) {
            vue.loadLevel(currentLevel);
        }


        TypeAdapter<Point2D> point2DAdapter = new TypeAdapter<>() {
            @Override
            public void write(JsonWriter out, Point2D value) throws IOException {
                if (value == null) {
                    out.nullValue();
                    return;
                }
                out.beginObject();
                out.name("x").value(value.getX());
                out.name("y").value(value.getY());
                out.endObject();
            }

            @Override
            public Point2D read(JsonReader in) throws IOException {
                if (in.peek() == JsonToken.NULL) {
                    in.nextNull();
                    return null;
                }
                double x = 0.0;
                double y = 0.0;
                in.beginObject();
                while (in.hasNext()) {
                    switch (in.nextName()) {
                        case "x" -> x = in.nextDouble();
                        case "y" -> y = in.nextDouble();
                        default -> in.skipValue();
                    }
                }
                in.endObject();
                return new Point2D(x, y);
            }
        };
        TypeAdapter<Image> imageAdapter = new TypeAdapter<>() {
            @Override
            public void write(JsonWriter out, Image value) throws IOException {
                if (value == null) {
                    out.nullValue();
                    return;
                }
                String url = value.getUrl();
                if (url == null || url.isBlank()) {
                    // Pixel-only or programmatic Image has no URL; omit or write null
                    out.nullValue();
                    return;
                }
                out.value(url);
            }

            @Override
            public Image read(JsonReader in) throws IOException {
                if (in.peek() == JsonToken.NULL) {
                    in.nextNull();
                    return null;
                }
                String url = in.nextString();
                return (url == null || url.isBlank()) ? null : new Image(url);
            }
        };
        ExclusionStrategy skipRandom = new ExclusionStrategy() {
            @Override
            public boolean shouldSkipField(FieldAttributes f) {
                return f.getDeclaredClass() == Random.class;
            }

            @Override
            public boolean shouldSkipClass(Class<?> clazz) {
                return clazz == Random.class;
            }
        };
        JsonDeserializer<GameObject> gameObjectDeserializer = (JsonElement json, Type typeOfT, JsonDeserializationContext context) -> {
            JsonObject obj = json.getAsJsonObject();

            if (obj.has("maillons") || obj.has("explosiveForce")) {
                return context.deserialize(json, SeaMine.class);
            }
            if (obj.has("estOuvert")) {
                return context.deserialize(json, Baril.class);
            }
            if (obj.has("ACCELERATION_RATE")) {
                return context.deserialize(json, Joueur.class);
            }
            if (obj.has("WIDTH_TO_HEIGHT_RATIO")) {
                if (obj.has("NEW_VELOCITE")) {
                    return context.deserialize(json, Piranha.class);
                }
                if (obj.has("hasBeenTouched")) {
                    return context.deserialize(json, Pufferfish.class);
                }
                return context.deserialize(json, EnemyFish.class);
            }
            if (obj.has("image") && obj.get("image").getAsString().contains("maillon")) {
                return context.deserialize(json, SeaMine.Maillon.class);
            }

            throw new JsonParseException("Unknown GameObject subclass for JSON: " + obj);
        };
        JsonDeserializer<GameObject> enemyDeserializer = (JsonElement json, Type typeOfT, JsonDeserializationContext context) -> {
            JsonObject obj = json.getAsJsonObject();

            if (obj.has("WIDTH_TO_HEIGHT_RATIO")) {
                if (obj.has("NEW_VELOCITE")) {
                    return context.deserialize(json, Piranha.class);
                }
                if (obj.has("hasBeenTouched")) {
                    return context.deserialize(json, Pufferfish.class);
                }
                return context.deserialize(json, EnemyFish.class);
            }

            throw new JsonParseException("Unknown Enemy subclass for JSON: " + obj);
        };
        vue.send(new GsonBuilder()
                .serializeSpecialFloatingPointValues()
                .addSerializationExclusionStrategy(skipRandom)
                .addDeserializationExclusionStrategy(skipRandom)
                .registerTypeAdapter(GameObject.class, gameObjectDeserializer)
                .registerTypeAdapter(Enemy.class, enemyDeserializer)
                .registerTypeAdapter(Point2D.class, point2DAdapter)
                .registerTypeAdapter(Image.class, imageAdapter)
                .setPrettyPrinting()
                .create().toJson(this, GameController.class));
    }

    public void checkCollisions(Collidable object) {
        for (int i = 0; i < objects.size(); i++) {
            var otherObject = objects.get(i);

            if (
                    object.getClass().equals(otherObject.getClass()) ||
                    object.getClass().getSuperclass().equals(otherObject.getClass().getSuperclass())
            ) {
                continue;
            }

            if (object.checkCollisions(otherObject)) {
                object.manageCollision(otherObject);
            }
        }
    }

    public void updateProjectileType(Projectiles projectileType) {
        currentProjectileType = projectileType;
        if (currentProjectileType == Projectiles.FishingNet) {
            fishingNet = new FishingNet(getJoueur().getPosition(), this, getJoueur());
            addObject(fishingNet);
        } else if (fishingNet != null){
            fishingNet.flagForDespawn();
        }
    }

    public Point2D getElectricalField(Point2D objectPos) {
        Point2D res = new Point2D(0, 0);

        for (Enemy enemy : enemies) {
            var enemyPos = enemy.getPosition().add(enemy.getTaille().multiply(0.5));
            var charge = enemy.getCHARGE();

            var electricalField = calculateElectricalField(objectPos, enemyPos, charge);
            res = new Point2D(res.getX() + electricalField.getX(), res.getY() + electricalField.getY());
        }

        return res;
    }

    public Point2D getPlayerElectricalField(Point2D objectPos) {
        var playerPos = joueur.getPosition().add(joueur.getTaille().multiply(0.5));
        var charge = joueur.getCHARGE();

        return calculateElectricalField(objectPos, playerPos, charge);
    }

    public Point2D calculateElectricalField(Point2D origin, Point2D otherPos, double charge) {
        var coulombConst = 200;

        var difference = origin.subtract(otherPos);
        var dist = Math.max(difference.magnitude(), 1);

        var moduleField = coulombConst * charge / Math.pow(dist, 2);
        return difference.normalize().multiply(moduleField);
    }

    public double getLimitLineX() {
        return this.limitLineX;
    }

    public void spawnProjectile(Point2D projectileSpawn, Projectiles projectile, GameObject whatFiredIt) {
        if (projectile == Projectiles.FishingNet) {
            fishingNet.throwFish();
        } else {
            var projectileFired = Projectiles.getProjectile(projectile, projectileSpawn, this, whatFiredIt);
            addObject(projectileFired);
        }
    }

    private void spawnEnemies() {
        var numEnemies = rng.nextInt(1, 6);

        for (int i = 0; i < numEnemies; i++) {
            var enemy = new EnemyFish(currentLevel, camera.getX(), this);
            addObject(enemy);
        }

        if (currentLevel > 5) {
            var numPiranhas = rng.nextInt(0, 3);
            for (int i = 0; i < numPiranhas; i++) {
                var enemy = new Piranha(currentLevel, this);
                addObject(enemy);
            }
        }

        if (currentLevel > 10) {
            var numPufferfishes = rng.nextInt(0, 3);
            for (int i = 0; i < numPufferfishes; i++) {
                var enemy = new Pufferfish(currentLevel, this);
                addObject(enemy);
            }
        }

        if (!objects.contains(seaMine) && camera.getX() < levelWidth - SCREEN_WIDTH - 10) {
            seaMine = new SeaMine(this, true);
            addObject(seaMine);
        }

        if (!objects.contains(requin) && currentLevel % Requin.LEVEL_APPEARANCE == 0) {
            requin = new Requin(this);
            addObject(requin);
        }
    }

    public void spawnBoss() {
        if (
                joueur.getPosition().getX() >= camera.getX() + SCREEN_WIDTH / 2 &&
                currentLevel % UBoat.APPEARANCE_LEVEL == 0 &&
                currentLevel >= 10 &&
                !objects.contains(uBoat) &&
                !bossSpawned
        ) {
            uBoat = new UBoat(camera);
            bossSpawned = true;
            objects.clear();
            enemies.clear();
            addObject(joueur);
            addObject(uBoat);
            limitLineX = SCREEN_WIDTH / 2;
            enableCameraLock();
            musicSystemManager.play(Music.BOSS.getPath());
        }
    }

    public void sendGameOver() {
        if (!gameOver) {
            timeSinceGameOver = time;
        }
        gameOver = true;
    }

    public void inputController() {
        for (Keybinds keybind : Keybinds.values()) {
            KeyCode code = keybind.getCode();
            if (currentlyPressedKeys.contains(code) || !Input.getTouches().contains(code)) {
                continue;
            }
            currentlyPressedKeys.add(code);

            if (keybind.equals(Keybinds.TOGGLE_DEBUG)) {
                vue.toggleDebugWindow();
                debugging = !debugging;
            }

            if (!debugging || keybind.ordinal() <= Keybinds.TOGGLE_DEBUG.ordinal()) {
                return;
            }

            switch (keybind) {
                case SWITCH_TO_ETOILE -> currentProjectileType = Projectiles.EtoileDeMer;
                case SWITCH_TO_HIPPOCAMPES -> currentProjectileType = Projectiles.TrioHippocampes;
                case SWITCH_TO_SARDINES -> currentProjectileType = Projectiles.BoiteSardines;
                case SWITCH_TO_HAMCON -> currentProjectileType = Projectiles.Hamecon;
                case SWITCH_TO_SHOCK_TORP -> currentProjectileType = Projectiles.ShockwaveTorpedo;
                case SWITCH_TO_ANCHOR -> currentProjectileType = Projectiles.Anchor;
                case SWITCH_TO_FISH_NET -> updateProjectileType(Projectiles.FishingNet);
                case REGEN_TO_MAX -> joueur.regenerateMaxHealth();
                case SKIP_LEVEL -> nextLevel();
                case SKIP_TO_END -> {
                    if (!isCameraLocked()) {
                        camera.adjustPositionX(6000 - camera.getX());
                        joueur.setPosition(new Point2D(6000, 250));
                    }
                }
                case TAKE_DAMAGE -> joueur.takeDamage(25, 0);
                case SHOW_ELEC_FORCES -> {
                    if (!showingForces) {
                        showingForces = true;
                    } else if (showingPlayerForces) {
                        showingPlayerForces = false;
                        showingForces = false;
                    } else {
                        showingPlayerForces = true;
                    }
                }
                case SHOW_POP_UP -> addObject(new PopUp(Achievements.SHARK_HUNTER));
                default -> System.out.println("Warning: Functionality not implemented for: " + keybind);
            }
        }
    }

    public void saveData() {
        savingSystemManager.saveData(
                new SavingSystemManager.SaveData(
                        currentSkin,
                        maxLevel,
                        Achievements.toJson(),
                        Keybinds.values()
                )
        );
    }

    public void loadSave() {
        SavingSystemManager.SaveData saveData = savingSystemManager.loadData();
        if (saveData != null) {
            setCurrentSkin(saveData.skin);
            maxLevel = saveData.maxLevel;
            String achievementList = saveData.achievementList;
            for (int i = 0; i < achievementList.length(); i++) {
                if (achievementList.charAt(i) == '1') {
                    Achievements.values()[i].setObtained(true);
                }
            }
            for (int i = 0; i < saveData.keybinds.length; i++) {
                Keybinds keybind = Keybinds.values()[i];
                keybind.setCode(saveData.keybinds[i]);
            }
        }
    }

    public static GameController loadController(String msg) {
        TypeAdapter<Point2D> point2DAdapter = new TypeAdapter<>() {
            @Override
            public void write(JsonWriter out, Point2D value) throws IOException {
                if (value == null) {
                    out.nullValue();
                    return;
                }
                out.beginObject();
                out.name("x").value(value.getX());
                out.name("y").value(value.getY());
                out.endObject();
            }

            @Override
            public Point2D read(JsonReader in) throws IOException {
                if (in.peek() == JsonToken.NULL) {
                    in.nextNull();
                    return null;
                }
                double x = 0.0;
                double y = 0.0;
                in.beginObject();
                while (in.hasNext()) {
                    switch (in.nextName()) {
                        case "x" -> x = in.nextDouble();
                        case "y" -> y = in.nextDouble();
                        default -> in.skipValue();
                    }
                }
                in.endObject();
                return new Point2D(x, y);
            }
        };
        TypeAdapter<Image> imageAdapter = new TypeAdapter<>() {
            @Override
            public void write(JsonWriter out, Image value) throws IOException {
                if (value == null) {
                    out.nullValue();
                    return;
                }
                String url = value.getUrl();
                if (url == null || url.isBlank()) {
                    // Pixel-only or programmatic Image has no URL; omit or write null
                    out.nullValue();
                    return;
                }
                out.value(url);
            }

            @Override
            public Image read(JsonReader in) throws IOException {
                if (in.peek() == JsonToken.NULL) {
                    in.nextNull();
                    return null;
                }
                String url = in.nextString();
                return (url == null || url.isBlank()) ? null : new Image(url);
            }
        };
        ExclusionStrategy skipRandom = new ExclusionStrategy() {
            @Override
            public boolean shouldSkipField(FieldAttributes f) {
                return f.getDeclaredClass() == Random.class;
            }

            @Override
            public boolean shouldSkipClass(Class<?> clazz) {
                return clazz == Random.class;
            }
        };
        JsonDeserializer<GameObject> gameObjectDeserializer = (JsonElement json, Type typeOfT, JsonDeserializationContext context) -> {
            JsonObject obj = json.getAsJsonObject();

            if (obj.has("maillons")) {
                return context.deserialize(json, SeaMine.class);
            }
            if (obj.has("estOuvert")) {
                return context.deserialize(json, Baril.class);
            }
            if (obj.has("ACCELERATION_RATE")) {
                return context.deserialize(json, Joueur.class);
            }
            if (obj.has("WIDTH_TO_HEIGHT_RATIO")) {
                if (obj.has("NEW_VELOCITE")) {
                    return context.deserialize(json, Piranha.class);
                }
                if (obj.has("hasBeenTouched")) {
                    return context.deserialize(json, Pufferfish.class);
                }
                return context.deserialize(json, EnemyFish.class);
            }
            if (obj.has("image") && obj.get("image").getAsString().contains("maillon")) {
                return context.deserialize(json, SeaMine.Maillon.class);
            }
            if (obj.has("titre")) {
                return context.deserialize(json, PopUp.class);
            }

            throw new JsonParseException("Unknown GameObject subclass for JSON: " + obj);
        };
        JsonDeserializer<GameObject> enemyDeserializer = (JsonElement json, Type typeOfT, JsonDeserializationContext context) -> {
            JsonObject obj = json.getAsJsonObject();

            if (obj.has("WIDTH_TO_HEIGHT_RATIO")) {
                if (obj.has("NEW_VELOCITE")) {
                    return context.deserialize(json, Piranha.class);
                }
                if (obj.has("hasBeenTouched")) {
                    return context.deserialize(json, Pufferfish.class);
                }
                return context.deserialize(json, EnemyFish.class);
            }

            throw new JsonParseException("Unknown Enemy subclass for JSON: " + obj);
        };
        return new GsonBuilder()
                .serializeSpecialFloatingPointValues()
                .addSerializationExclusionStrategy(skipRandom)
                .addDeserializationExclusionStrategy(skipRandom)
                .registerTypeAdapter(GameObject.class, gameObjectDeserializer)
                .registerTypeAdapter(Enemy.class, enemyDeserializer)
                .registerTypeAdapter(Point2D.class, point2DAdapter)
                .registerTypeAdapter(Image.class, imageAdapter)
                //.setPrettyPrinting()
                .create().fromJson(msg, GameController.class);
    }

    public void addClientInfos(ClientController client, MainJavaFX vue) {
        this.vue = vue;
        this.savingSystemManager = new SavingSystemManager();
        this.musicSystemManager = new MusicSystemManager();
        camera.setController(this);
        rng = new Random();
        joueur = client.getJoueur();
        addObject(joueur);
        currentProjectileType = client.getCurrentProjectileType();
        currentSkin = client.getCurrentSkin();
    }

    public void getAchievement(Achievements achievement) {
        achievement.setObtained(true);
        addObject(new PopUp(achievement));
    }

    public boolean isCameraLocked() {
        return cameraLocked;
    }

    public void enableCameraLock() {
        cameraLocked = true;
    }

    public void disableCameraLock() {
        cameraLocked = false;
        setLimitLineX(SCREEN_WIDTH / 5);
    }

    public void setLimitLineX(double limitLineX) {
        this.limitLineX = limitLineX;
    }
}
