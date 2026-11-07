package com.example.tp2;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;

public class MainJavaFX extends Application {
    public static final double WIDTH = 900, HEIGHT = 520;
    public Pane root = new Pane();
    public Scene scene = new Scene(root, WIDTH, HEIGHT);
    public Canvas bgCanvas = new Canvas(WIDTH, HEIGHT);
    public Canvas actionCanvas = new Canvas(WIDTH, HEIGHT);
    public GraphicsContext bgContext = bgCanvas.getGraphicsContext2D();
    public GraphicsContext actionContext = actionCanvas.getGraphicsContext2D();
    public GameController controller = new GameController();

    public enum Plan {ACCUEIL, GAMEPLAY, INFOS, PAUSED};
    public Plan curentPlan = Plan.ACCUEIL;

    public Random random = new Random();

    @Override
    public void start(Stage stage) throws IOException {
        addAll();

        AnimationTimer timer = new AnimationTimer() {
            long lastTime = System.nanoTime();

            @Override
            public void handle(long now) {
                double deltaTemps = (now - lastTime) * 1e-9;

                if (curentPlan == Plan.GAMEPLAY) {
                    actionContext.clearRect(0, 0, WIDTH, HEIGHT);
                    controller.nextTick(deltaTemps, actionContext, curentPlan);
                }

                lastTime = now;
            }
        };
        timer.start();

        scene.setOnKeyPressed((e)->{
            if(e.getCode() == KeyCode.ESCAPE){
                switch (curentPlan) {
                    case Plan.ACCUEIL:
                        Platform.exit(); //Ferme JavaFX
                    default :
                        curentPlan = Plan.ACCUEIL;
                        addAll();
                }
            } else if (e.getCode() == KeyCode.P) {
                if (curentPlan == Plan.GAMEPLAY) {
                    curentPlan = Plan.PAUSED;

                    actionContext.setFill(Color.color(0, 0, 0, 0.5));
                    actionContext.fillRect(0, 0, WIDTH, HEIGHT);

                    Label paused = new Label("PAUSED");
                    paused.setLayoutX((WIDTH - 225) / 2);
                    paused.setLayoutY((HEIGHT - 125) / 2);
                    paused.setFont(Font.font(64));
                    paused.setTextFill(Color.WHITE);
                    root.getChildren().add(paused);
                }
            } else {
                Input.setKeyPressed(e.getCode(), true);
                if (curentPlan == Plan.GAMEPLAY) {
                    controller.inputController();
                }
            }
        });

        scene.setOnKeyReleased((e)->{
            Input.setKeyPressed(e.getCode(),false);
        });

        stage.setTitle("Gontrand le Flétan");
        Image icone = new Image(getClass().getResourceAsStream("/gontrand/gontrand.png"));
        stage.getIcons().add(icone);
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Réintialise la fenêtre puis ajoute tous les composants du plan à la fenêtre
     */
    public void addAll() {
        root.getChildren().clear();
        switch (curentPlan) {
            case Plan.ACCUEIL:
                addMenu();
                break;
            case Plan.GAMEPLAY:
                addGameplay();
                controller.nextLevel(actionContext);
                break;
            case Plan.INFOS:
                addInfos();
                break;
        }
    }

    public void addMenu() {
        Rectangle background = new Rectangle(WIDTH, HEIGHT, Color.color((double) 42 /255, (double) 127 /255, 1));
        root.getChildren().add(background);

        //Permet de recentrer l'accueil
        HBox hBox = new HBox();
        hBox.setPrefSize(WIDTH, HEIGHT);
        hBox.setAlignment(Pos.CENTER);

        VBox accueil = new VBox(10);
        accueil.setAlignment(Pos.CENTER);

        ImageView logo = new ImageView(new Image("logo.png"));
        logo.setPreserveRatio(true);
        logo.setFitHeight(450);

        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER);

        Button btnJouer = new Button("Jouer !");
        Button btnInfos = new Button("Infos");

        btnJouer.setOnAction(event -> {
            curentPlan = Plan.GAMEPLAY;
            addAll();
        });

        btnInfos.setOnAction(event -> {
            curentPlan = Plan.INFOS;
            addAll();
        });

        buttons.getChildren().addAll(btnJouer, btnInfos);

        accueil.getChildren().addAll(logo, buttons);
        hBox.getChildren().add(accueil);
        root.getChildren().add(hBox);
    }

    public void addGameplay() {
        root.getChildren().add(bgCanvas);
        root.getChildren().add(actionCanvas);

        bgContext.setFill(Color.color(0, random.nextDouble(64, 192)/255, 1));
        bgContext.fillRect(0, 0, WIDTH, HEIGHT);
        //ImageView background = new ImageView(new Image(""));
    }

    public void addInfos() {
        Rectangle background = new Rectangle(WIDTH, HEIGHT, Color.color((double) 42 /255, (double) 127 /255, 1));
        root.getChildren().add(background);

        //Permet de recentrer l'accueil
        HBox hBox = new HBox();
        hBox.setPrefSize(WIDTH, HEIGHT);
        hBox.setAlignment(Pos.CENTER);

        VBox infos = new VBox(15);
        infos.setAlignment(Pos.CENTER);

        Label titre = new Label("Gontrand le Flétan");
        titre.setFont(Font.font("Arial", 52));

        int nbpoissons = 1;
        try {
            //Calcule un nombre aléatoire selon le nombre de poissons dans le fichier poissons
            URL url = getClass().getResource("/poissons");
            Path path = Paths.get(url.toURI());

            int len = (int) Files.list(path).count();
            nbpoissons = random.nextInt(1, len + 1);
        } catch (NullPointerException | IOException e) {
            e.printStackTrace();
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        ImageView poisson = new ImageView(new Image(getClass().getResourceAsStream("/poissons/poisson"+nbpoissons+".png")));
        poisson.setPreserveRatio(true);
        poisson.setFitHeight(165);

        Label nom1 = new Label("Par Oliver");
        nom1.setFont(Font.font("Arial", 36));

        Label nom2 = new Label("Et Ryan Driouech");
        nom2.setFont(Font.font("Arial", 36));

        Label desc = new Label("Travail remis à Nicolas Hurtubise et Raouf Babari. Graphismes adaptés de https://game-icons.net/ et de https://openclipart.org/. Développé dans le cadre du cours 420-SF3-RE - Développement d'applications dans un environnement graphique, au Collège de Bois-de-Boulogne.");
        desc.setFont(Font.font("Arial"));
        desc.setWrapText(true);
        desc.setMaxWidth(WIDTH*0.75);

        Button btnRetour = new Button("Retour");
        btnRetour.setOnAction(event -> {
            curentPlan = Plan.ACCUEIL;
            addAll();
        });

        infos.getChildren().addAll(titre, poisson, nom1, nom2, desc, btnRetour);
        hBox.getChildren().add(infos);
        root.getChildren().add(hBox);
    }
}
