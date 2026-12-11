package com.example.tp2.game;

import com.example.tp2.game.GameObjects.Joueur;
import com.example.tp2.game.types.*;
import com.google.gson.Gson;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Random;

public class MainJavaFX extends Application {
    public static final double SCREEN_WIDTH = 900, SCREEN_HEIGHT = 520;
    public static double levelWidth = SCREEN_WIDTH * 8, levelHeight = 520;
    public static final Color DEF_BACKGROUND_COLOR = Color.color(42 / 255.0, 127 / 255.0, 1);

    public Pane root = new Pane();
    public Scene scene = new Scene(root, SCREEN_WIDTH, SCREEN_HEIGHT);
    public Stage mainWindow, debugWindow;
    public Pane camera = new Pane();
    public Canvas bgCanvas = new Canvas(levelWidth, levelHeight);
    public Canvas actionCanvas = new Canvas(levelWidth, levelHeight);
    public Canvas GUICanvas = new Canvas(SCREEN_WIDTH, SCREEN_HEIGHT);
    public GraphicsContext bgContext = bgCanvas.getGraphicsContext2D();
    public GraphicsContext actionContext = actionCanvas.getGraphicsContext2D();
    public GraphicsContext GUIContext = GUICanvas.getGraphicsContext2D();
    public VBox pauseMenu = new VBox(10);
    public VBox optionMenu = new VBox(10);

    public Plan currentPlan = Plan.ACCUEIL;
    public ClientController client;
    public GameController controller = new GameController(this);
    public Random random = new Random();

    public boolean paused = false;

    private Gson gson = new Gson();

    //Internet things

    private final Label statusLabel = new Label("Connecting...");

    private Socket socket;
    private PrintWriter out;
    private String host = "localhost";
    private int port = 5555;
    public int nbPlayer;

    @Override
    public void start(Stage stage) {
        loadMainMenu();
        this.mainWindow = stage;

        AnimationTimer timer = new AnimationTimer() {
            long lastTime = System.nanoTime();

            @Override
            public void handle(long now) {
                double deltaTemps = (now - lastTime) * 1e-9;

                if (currentPlan == Plan.GAMEPLAY && !paused) {
                    actionContext.clearRect(0, 0, levelWidth, levelHeight);
                    loadGUI();
                    controller.nextTick(deltaTemps, actionContext);
                }

                lastTime = now;
            }
        };
        timer.start();

        resetEventsHandler();

        stage.setTitle("Gontrand le Flétan");
        Image icone = ResourcesManager.getImageFromPackage("/gontrand/gontrand.png");
        stage.getIcons().add(icone);
        stage.setResizable(false);
        stage.setScene(scene);
        stage.setOnCloseRequest(_ -> Platform.exit());
        stage.show();

        connectInBackground();
    }

    private void resetEventsHandler() {
        scene.setOnKeyPressed(null);
        scene.setOnKeyReleased(null);
        scene.setOnMousePressed(null);

        scene.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case ESCAPE -> {
                    if (currentPlan == Plan.ACCUEIL) {
                        Platform.exit();
                        return;
                    }
                    loadNewScreen(Plan.ACCUEIL);
                    paused = false;
                }
                case P -> {
                    if (currentPlan == Plan.GAMEPLAY) {
                        paused = !paused;
                        GUIContext.setFill(Color.color(0, 0, 0, 0.5));
                        GUIContext.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
                        loadPausedMenu();
                    }
                }
                default -> {
                    Input.setKeyPressed(e.getCode(), true);
                    if (currentPlan == Plan.GAMEPLAY) {
                        controller.inputController();
                    }
                }
            }
        });

        scene.setOnKeyReleased(e -> Input.setKeyPressed(e.getCode(), false));

        scene.setOnMousePressed(e -> System.out.println("x : " + e.getX() + ", y : " + e.getY()));
    }

    private void loadPausedMenu() {
        pauseMenu.getChildren().clear();
        optionMenu.getChildren().clear();
        root.getChildren().remove(pauseMenu);
        root.getChildren().remove(optionMenu);

        if (paused) {
            pauseMenu.setPrefSize(SCREEN_WIDTH, SCREEN_HEIGHT);
            pauseMenu.setAlignment(Pos.CENTER);

            Label lpaused = new Label("PAUSED");
            lpaused.setFont(Font.font(64));
            lpaused.setTextFill(Color.WHITE);

            Button btnOptions = new Button("Options");

            Button btnRetour = new Button("Retour");

            btnOptions.setOnAction(_ -> loadOptions());
            btnRetour.setOnAction(_ -> {
                paused = false;
                loadPausedMenu();
            });

            pauseMenu.getChildren().addAll(lpaused, btnOptions, btnRetour);
            root.getChildren().add(pauseMenu);
        }
    }

    public void loadOptions() {
        pauseMenu.getChildren().clear();
        optionMenu.getChildren().clear();
        root.getChildren().remove(pauseMenu);
        root.getChildren().remove(optionMenu);

        optionMenu.setPrefSize(SCREEN_WIDTH, SCREEN_HEIGHT);
        optionMenu.setAlignment(Pos.CENTER);

        Label titre = new Label("OPTIONS");
        titre.setFont(Font.font(64));
        titre.setTextFill(Color.WHITE);

        Slider musicVolumeSlider = new Slider(0, 100, controller.getMusicSystemManager().getVolume());
        musicVolumeSlider.adjustValue(controller.getMusicSystemManager().getVolume());
        musicVolumeSlider.setMaxWidth(300);

        Label lVolume = new Label("Volume : " + Math.round(musicVolumeSlider.getValue()));
        lVolume.setTextFill(Color.WHITE);

        musicVolumeSlider.valueProperty().addListener((_, _, newVolume) -> {
            controller.getMusicSystemManager().setVolume(newVolume.doubleValue() / 100);
            lVolume.setText("Volume : " + Math.round(newVolume.doubleValue()));
        });

        Button btnKeybinds = new Button("Change keybinds");

        Button btnSkin = new Button("Change skin");

        Button btnRetour = new Button("Retour");

        btnKeybinds.setOnAction(_ -> loadKeybindsMenu());
        btnSkin.setOnAction(_ -> loadSkinMenu());
        btnRetour.setOnAction(_ -> {
            if (paused) {
                loadPausedMenu();
            } else {
                loadNewScreen(Plan.ACCUEIL);
            }
        });

        optionMenu.getChildren().addAll(titre, lVolume, musicVolumeSlider, btnKeybinds, btnSkin, btnRetour);
        root.getChildren().add(optionMenu);
    }

    private void loadKeybindsMenu() {
        pauseMenu.getChildren().clear();
        optionMenu.getChildren().clear();
        root.getChildren().remove(pauseMenu);
        root.getChildren().remove(optionMenu);

        Label titleKeybinds = new Label("Controls : ");
        titleKeybinds.setTextFill(Color.WHITE);
        titleKeybinds.setFont(Font.font("Arial", FontWeight.BOLD, 40));

        optionMenu.getChildren().add(titleKeybinds);
        ScrollPane keybindSetter = new ScrollPane();
        VBox keybinds = new VBox();

        keybindSetter.setFitToWidth(true);
        keybindSetter.setContent(keybinds);
        keybindSetter.setStyle("-fx-background-color: #2A7FFF; -fx-background: #2A7FFF;");

        for (Keybinds keybind : Keybinds.values()) {
            switch (keybind) {
                case MOVING_RIGHT -> {
                    Label playerLabel = new Label("Player Actions");
                    playerLabel.setTextFill(Color.WHITE);
                    playerLabel.setFont(Font.font(25));
                    playerLabel.setAlignment(Pos.CENTER);
                    keybinds.getChildren().add(playerLabel);

                }
                case TOGGLE_DEBUG -> {
                    Label debugLabel = new Label("Debug Mode");
                    debugLabel.setTextFill(Color.WHITE);
                    debugLabel.setFont(Font.font(25));
                    debugLabel.setAlignment(Pos.CENTER);
                    keybinds.getChildren().add(debugLabel);
                }
            }

            HBox hBox = new HBox(20);
            hBox.setPrefSize(500, 50);
            hBox.setAlignment(Pos.CENTER);

            Label lKeybind = new Label(keybind.getDescription());
            lKeybind.setTextFill(Color.WHITE);
            lKeybind.setFont(Font.font(25));

            Button btnKeybind = new Button(keybind.getCode().toString());
            btnKeybind.setFocusTraversable(false);
            btnKeybind.setDefaultButton(false);
            btnKeybind.setOnAction(_ -> setKeybind(keybind, btnKeybind));

            hBox.getChildren().addAll(lKeybind, btnKeybind);
            keybinds.getChildren().add(hBox);
        }

        optionMenu.getChildren().add(keybindSetter);

        Button btnRetour = new Button("Retour");
        btnRetour.setFocusTraversable(false);
        btnRetour.setDefaultButton(false);

        btnRetour.setOnAction(_ -> {
            controller.saveData();
            loadOptions();
        });

        optionMenu.getChildren().add(btnRetour);
        root.getChildren().add(optionMenu);
    }

    private void setKeybind(Keybinds keybind, Button btnKeybind) {
        if (!btnKeybind.getText().equals("> <")) {
            btnKeybind.setText("> <");
            btnKeybind.setTextFill(Color.BLACK);
        }
        if (btnKeybind.getText().equals("> <")) {
            scene.setOnKeyPressed(keyEvent -> {
                if (keyEvent.getCode() != KeyCode.ESCAPE) {
                    keybind.setCode(keyEvent.getCode());
                }
                btnKeybind.setText(keybind.getCode().toString());
                for (Keybinds keybinds : Keybinds.values()) {
                    if (keybind == keybinds && keybind.getCode() != keyEvent.getCode()) {
                        btnKeybind.setTextFill(Color.RED);
                    }
                }
                scene.setOnKeyPressed(null);
                resetEventsHandler();
            });
        }
    }

    private void loadSkinMenu() {
        pauseMenu.getChildren().clear();
        optionMenu.getChildren().clear();
        root.getChildren().remove(pauseMenu);
        root.getChildren().remove(optionMenu);

        Label titleSkins = new Label("Skins : ");
        titleSkins.setTextFill(Color.WHITE);
        titleSkins.setFont(Font.font("Arial", FontWeight.BOLD, 40));

        optionMenu.getChildren().add(titleSkins);

        HBox skinBox = new HBox(20);
        skinBox.setAlignment(Pos.CENTER);

        VBox skinNameBox = new VBox(20);

        ToggleGroup toggleGroupSkins = new ToggleGroup();

        for (Skins skin : Skins.values()) {
            RadioButton btnSkin = new RadioButton(skin.toString());
            btnSkin.setTextFill(Color.WHITE);
            btnSkin.setToggleGroup(toggleGroupSkins);

            if (skin == controller.getCurrentSkin()) {
                btnSkin.setSelected(true);
            }

            btnSkin.setOnAction(_ -> {
                controller.setCurrentSkin(skin);
                loadSkinMenu();
            });

            skinNameBox.getChildren().add(btnSkin);
        }

        skinBox.getChildren().add(skinNameBox);

        ImageView skinImage = new ImageView(controller.getCurrentSkin().getImage());

        skinBox.getChildren().add(skinImage);

        optionMenu.getChildren().add(skinBox);


        Button btnRetour = new Button("Retour");

        btnRetour.setOnAction(_ -> {
            controller.saveData();
            loadOptions();
        });

        optionMenu.getChildren().add(btnRetour);
        root.getChildren().add(optionMenu);
    }

    public void refreshCamera(double x, double y) {
        camera.setLayoutX(-x);
        camera.setLayoutY(-y);
    }

    /**
     * Réintialise la fenêtre puis ajoute tous les composants du plan à la fenêtre
     */
    public void loadNewScreen(Plan selectedPlan) {
        currentPlan = selectedPlan;
        root.getChildren().clear();
        camera.getChildren().clear();
        switch (selectedPlan) {
            case ACCUEIL -> loadMainMenu();
            case GAMEPLAY -> {
                controller.startGame();
                loadGameplay();
            }
            case OPTIONS -> {
                Rectangle background = new Rectangle(SCREEN_WIDTH, SCREEN_HEIGHT, DEF_BACKGROUND_COLOR);
                root.getChildren().add(background);
                loadOptions();
            }
            case STATS -> loadStats();
            case INFOS -> loadInfos();
        }
    }

    public void loadMainMenu() {
        Rectangle background = new Rectangle(SCREEN_WIDTH, SCREEN_HEIGHT, DEF_BACKGROUND_COLOR);
        root.getChildren().add(background);

        //Permet de recentrer l'accueil
        HBox hBox = new HBox();
        hBox.setPrefSize(SCREEN_WIDTH, SCREEN_HEIGHT);
        hBox.setAlignment(Pos.CENTER);

        VBox accueil = new VBox(10);
        accueil.setAlignment(Pos.CENTER);

        root.getChildren().add(statusLabel);

        ImageView logo = new ImageView(new Image("logo.png"));
        logo.setPreserveRatio(true);
        logo.setFitHeight(450);

        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER);

        Button btnJouer = new Button("Jouer !");
        btnJouer.setOnAction(_ -> loadNewScreen(Plan.GAMEPLAY));

        Button btnOptions = new Button("Options");
        btnOptions.setOnAction(_ -> loadNewScreen(Plan.OPTIONS));

        Button btnStats = new Button("Stats");
        btnStats.setOnAction(_ -> loadNewScreen(Plan.STATS));

        Button btnInfos = new Button("Infos");
        btnInfos.setOnAction(_ -> loadNewScreen(Plan.INFOS));

        buttons.getChildren().addAll(btnJouer, btnOptions, btnStats, btnInfos);

        accueil.getChildren().addAll(logo, buttons);
        hBox.getChildren().add(accueil);
        root.getChildren().add(hBox);
    }

    public void loadGameplay() {
        bgCanvas = new Canvas(levelWidth, levelHeight);
        actionCanvas = new Canvas(levelWidth, levelHeight);

        actionContext = actionCanvas.getGraphicsContext2D();
        bgContext = bgCanvas.getGraphicsContext2D();

        root.getChildren().clear();
        camera.getChildren().clear();
        camera.getChildren().add(bgCanvas);
        camera.getChildren().add(actionCanvas);
        root.getChildren().add(camera);
        root.getChildren().add(GUICanvas);

        //Eau
        bgContext.setFill(Color.hsb(random.nextInt(190, 270), 0.84, 1));
        bgContext.fillRect(0, 0, levelWidth, levelHeight);

        //Decor
        int spacing = 0;
        for (int i = 0; i * 120 < levelWidth; i++) {
            bgContext.drawImage(ResourcesManager.getDecor(-1, -1), 80 * i + spacing, levelHeight - 119 + 10);
            spacing += random.nextInt(50, 100);
        }

        loadGUI();
    }

    public void loadGUI() {
        GUIContext.clearRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        //Health Bar
        GUIContext.setStroke(Color.WHITE);
        GUIContext.strokeRect(20, 20, 150, 40);
        GUIContext.setFill(Color.WHITE);
        GUIContext.fillRect(20, 20, controller.getJoueur().getPercentageHealth() * 150, 40);

        //Icon Projectile
        GUIContext.drawImage(ResourcesManager.getResizedImageFromPackage(controller.getCurrentProjectileType().getImagePath(), 36, 36), 180, 20);
    }

    public void loadStats() {
        Rectangle background = new Rectangle(SCREEN_WIDTH, SCREEN_HEIGHT, DEF_BACKGROUND_COLOR);
        root.getChildren().add(background);

        VBox StatsBox = new VBox(10);
        StatsBox.setPrefSize(SCREEN_WIDTH, SCREEN_HEIGHT);
        StatsBox.setAlignment(Pos.CENTER);

        Label titre = new Label("Stats : ");
        titre.setFont(Font.font("System", FontWeight.BOLD, 52));
        titre.setTextFill(Color.WHITE);

        StatsBox.getChildren().add(titre);

        Label lmaxLevel = new Label("Max level : " + controller.getMaxLevel());
        lmaxLevel.setFont(Font.font(20));
        lmaxLevel.setTextFill(Color.WHITE);

        StatsBox.getChildren().add(lmaxLevel);

        Button btnAchievements = new Button("Achievements");

        Button btnRetour = new Button("Retour");

        btnAchievements.setOnAction(_ -> loadAchievements());
        btnRetour.setOnAction(_ -> loadNewScreen(Plan.ACCUEIL));

        StatsBox.getChildren().addAll(btnAchievements, btnRetour);
        root.getChildren().add(StatsBox);
    }

    public void loadAchievements() {
        Rectangle background = new Rectangle(SCREEN_WIDTH, SCREEN_HEIGHT, DEF_BACKGROUND_COLOR);
        root.getChildren().add(background);

        VBox achievementRows = new VBox(30);
        achievementRows.setPrefSize(SCREEN_WIDTH, SCREEN_HEIGHT);
        achievementRows.setAlignment(Pos.CENTER);

        Label titre = new Label("Achievements");
        titre.setFont(Font.font("System", FontWeight.BOLD, 52));
        titre.setTextFill(Color.WHITE);

        achievementRows.getChildren().add(titre);

        //int nbAchievementsPerRow = 6; FOR LATER USAGE
        for (int j = 0; j < 1; j++) {
            HBox achievementRow = new HBox(10);
            achievementRow.setPrefSize(SCREEN_WIDTH, SCREEN_HEIGHT);
            achievementRow.setAlignment(Pos.CENTER);

            for (int i = 0; i < Achievements.values().length; i++) {
                VBox achievementEmplacement = new VBox();
                achievementRow.setPrefSize(SCREEN_WIDTH, 50);
                achievementEmplacement.setAlignment(Pos.CENTER);

                ImageView achievementBadge = new ImageView(Achievements.images[i]);
                achievementBadge.setPreserveRatio(true);
                achievementBadge.setFitHeight(50);

                Label achievementTitle = new Label(Achievements.names[i]);
                if (Achievements.values()[i].isObtained) {
                    achievementTitle.setTextFill(Color.color(0, 1, 0, 1));
                } else {
                    achievementTitle.setTextFill(Color.RED);
                }

                achievementEmplacement.getChildren().addAll(achievementBadge, achievementTitle);
                achievementRow.getChildren().add(achievementEmplacement);
            }

            achievementRows.getChildren().add(achievementRow);
        }

        Button btnRetour = new Button("Retour");

        btnRetour.setOnAction(_ -> loadNewScreen(Plan.STATS));

        achievementRows.getChildren().add(btnRetour);
        root.getChildren().add(achievementRows);
    }

    public void loadInfos() {
        Rectangle background = new Rectangle(SCREEN_WIDTH, SCREEN_HEIGHT, DEF_BACKGROUND_COLOR);
        root.getChildren().add(background);

        //Permet de recentrer l'accueil
        HBox hBox = new HBox();
        hBox.setPrefSize(SCREEN_WIDTH, SCREEN_HEIGHT);
        hBox.setAlignment(Pos.CENTER);

        VBox infos = new VBox(15);
        infos.setAlignment(Pos.CENTER);

        Label titre = new Label("Gontrand le Flétan");
        titre.setFont(Font.font("Arial", 52));

        ImageView poisson = new ImageView(ResourcesManager.getFish(120, 104));

        poisson.setPreserveRatio(true);
        poisson.setFitHeight(165);

        Label nom1 = new Label("Par Oliver Joseph Bouchard-Montalbo");
        nom1.setFont(Font.font("Arial", 36));

        Label nom2 = new Label("Et Ryan Driouech");
        nom2.setFont(Font.font("Arial", 36));

        Label desc = new Label("Travail remis à Nicolas Hurtubise et Raouf Babari. Graphismes adaptés de https://game-icons.net/ et de https://openclipart.org/. Développé dans le cadre du cours 420-SF3-RE - Développement d'applications dans un environnement graphique, au Collège de Bois-de-Boulogne.");
        desc.setFont(Font.font("Arial"));
        desc.setWrapText(true);
        desc.setMaxWidth(SCREEN_WIDTH * 0.75);

        Button btnRetour = new Button("Retour");

        btnRetour.setOnAction(_ -> loadNewScreen(Plan.ACCUEIL));

        infos.getChildren().addAll(titre, poisson, nom1, nom2, desc, btnRetour);
        hBox.getChildren().add(infos);
        root.getChildren().add(hBox);
    }

    public void loadLevel(int currentLevel) {
        GUIContext.setFill(Color.WHITE);
        GUIContext.setFont(Font.font(64));
        GUIContext.fillText("LEVEL " + currentLevel, (SCREEN_WIDTH - 224) / 2, (SCREEN_HEIGHT) / 2);
    }

    public void loadGameOver() {
        GUIContext.setFill(Color.DARKRED);
        GUIContext.setFont(Font.font(64));
        GUIContext.fillText("FIN DE PARTIE", (SCREEN_WIDTH - 416) / 2, (SCREEN_HEIGHT) / 2);
    }

    public void toggleDebugWindow() {
        if (debugWindow != null) {
            if (debugWindow.isShowing()) {
                debugWindow.hide();
            } else {
                debugWindow.show();
                mainWindow.requestFocus();
            }
            return;
        }

        var debugRoot = new VBox();
        debugRoot.setAlignment(Pos.TOP_LEFT);
        debugRoot.setStyle("-fx-background-color: #2A7FFF;");

        var debugTitle = new Label("Debug Keybinds");
        debugTitle.setTextFill(Color.WHITE);
        debugTitle.setFont(Font.font(25));
        debugRoot.getChildren().add(debugTitle);

        for (int i = Keybinds.TOGGLE_DEBUG.ordinal() + 1; i < Keybinds.values().length; i++) {
            var keybind = Keybinds.values()[i];

            if (keybind == Keybinds.SWITCH_TO_ETOILE) {
                var debugKeybindLabel = new Label("Switch Projectiles");
                debugKeybindLabel.setTextFill(Color.WHITE);
                debugKeybindLabel.setFont(Font.font(20));
                debugRoot.getChildren().add(debugKeybindLabel);
            }

            var debugLabel = new Label(keybind.getCode().getName() + ": " + keybind.getDescription());
            debugLabel.setTextFill(Color.WHITE);
            debugLabel.setFont(Font.font(16));
            debugRoot.getChildren().add(debugLabel);
        }

        var debugScene = new Scene(debugRoot, 200, SCREEN_HEIGHT);

        debugWindow = new Stage();
        debugWindow.setResizable(false);
        debugWindow.setX(mainWindow.getX() + mainWindow.getWidth());
        debugWindow.setY(mainWindow.getY());
        debugWindow.setHeight(mainWindow.getHeight());
        debugWindow.setScene(debugScene);
        debugWindow.show();
        mainWindow.requestFocus();
    }

    public void debugDraw() {
        GUIContext.setFill(Color.RED);
        GUIContext.fillRect(controller.getLimitLineX(), 0, 5, SCREEN_HEIGHT);
        GUIContext.setFill(Color.WHITE);
        GUIContext.setFont(Font.font(12));
        GUIContext.fillText("NB Poissons: " + controller.getNbFish(), 20, 80);
        GUIContext.fillText("NB Projectiles:  " + controller.getNbProjectiles(), 20, 100);
        GUIContext.fillText("Position Gontrand: " + (controller.getJoueur().getPosition().getX() * 100 / levelWidth) + "%", 20, 120);
        GUIContext.fillText("Vie UBoat : " + (controller.getuBoat().getPercentageHealth() * 100) + "%", 20, 140);
    }

    public static double getLevelWidth() {
        return levelWidth;
    }

    public static double getLevelHeight() {
        return levelHeight;
    }

    //Internet things

    @Override
    public void init() {
        var rawArgs = getParameters().getRaw();
        if (rawArgs.size() >= 1 && !rawArgs.get(0).isBlank()) {
            host = rawArgs.get(0).trim();
        }
        if (rawArgs.size() >= 2) {
            try {
                int parsed = Integer.parseInt(rawArgs.get(1).trim());
                if (parsed > 0 && parsed <= 65535) {
                    port = parsed;
                }
            } catch (NumberFormatException ignored) {
                // Keep default port 5555
            }
        }
    }

    private void connectInBackground() {
        Thread netThread = new Thread(() -> {
            try {
                socket = new Socket(host, port);
                out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                String line;
                while ((line = in.readLine()) != null) {
                    handleServerMessage(line);
                }
            } catch (IOException e) {
                Platform.runLater(() -> {
                    statusLabel.setText("Disconnected from server.");
                    //disableAllCells();
                });
            }
        });
        netThread.setDaemon(true);
        netThread.start();
    }

    private void handleServerMessage(String msg) {
        Platform.runLater(() -> {
            if (msg.startsWith("INIT:")) {
                nbPlayer = Integer.parseInt(msg.substring("INIT:".length()));
                loadNewScreen(Plan.GAMEPLAY);
            } else if (msg.startsWith("JSON:") && nbPlayer != 0) {
                System.out.println(msg.substring("JSON:".length()));
                controller = GameController.loadController(msg.substring("JSON:".length()));
                controller.addClientInfos(client, this);
                System.out.println("SUCCESS");
            }
        });
    }

    public void send(String msg) {
        out.println("GAME:"+msg.replace("\n", " "));
    }

    @Override
    public void stop() throws IOException {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
