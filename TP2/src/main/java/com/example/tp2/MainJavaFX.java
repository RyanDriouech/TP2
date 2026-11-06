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
import javafx.stage.Stage;

import java.io.IOException;

public class MainJavaFX extends Application {
    public static final double WIDTH = 1000, HEIGHT = 750;
    public Pane root = new Pane();
    public Scene scene = new Scene(root, 1000, 750);
    public Canvas bgCanvas = new Canvas(WIDTH, HEIGHT);
    public Canvas actionCanvas = new Canvas(WIDTH, HEIGHT);
    public GraphicsContext bgContext = bgCanvas.getGraphicsContext2D();
    public GraphicsContext actionContext = actionCanvas.getGraphicsContext2D();
    public GameController controller = new GameController();

    public enum Plan {ACCUEIL, GAMEPLAY, INFOS};
    public Plan cuurentPlan = Plan.ACCUEIL;

    @Override
    public void start(Stage stage) throws IOException {
        addAll();

        AnimationTimer timer = new AnimationTimer() {
            long lastTime = System.nanoTime();

            @Override
            public void handle(long now) {
                double deltaTemps = (now - lastTime) * 1e-9;

                actionContext.clearRect(0, 0, WIDTH, HEIGHT);
                
                controller.nextTick(deltaTemps, actionContext, cuurentPlan);
                
                lastTime = now;
            }
        };
        timer.start();

        scene.setOnKeyPressed((e)->{
            if(e.getCode()== KeyCode.ESCAPE){
                //Ferme JavaFX
                Platform.exit();
            } else{
                Input.setKeyPressed(e.getCode(), true);
                //System.out.println(e.getCode());
            }
        });

        scene.setOnKeyReleased((e)->{
            Input.setKeyPressed(e.getCode(),false);
        });

        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Réintialise la fenêtre puis ajoute tous les composants du plan à la fenêtre
     */
    public void addAll() {
        root.getChildren().clear();
        switch (cuurentPlan) {
            case Plan.ACCUEIL:
                addMenu();
                break;
            case Plan.GAMEPLAY:
                addGameplay();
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
        //hBox.setPrefHeight(HEIGHT);
        accueil.setAlignment(Pos.CENTER);

        ImageView logo = new ImageView(new Image("logo.png"));

        HBox buttons = new HBox(10);
        //hBox.setAlignment(Pos.CENTER);

        Button btnJouer = new Button("Jouer !");
        Button btnInfos = new Button("Infos");

        btnJouer.setOnAction(event -> {
            cuurentPlan = Plan.GAMEPLAY;
            addAll();
        });

        btnInfos.setOnAction(event -> {
            cuurentPlan = Plan.INFOS;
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

        bgContext.setFill(Color.BLUE);
        bgContext.fillRect(0, 0, WIDTH, HEIGHT);
        //ImageView background = new ImageView(new Image(""));
    }

    public void addInfos() {
        VBox vBox = new VBox(10);

        Label titre = new Label("Gordon Ramsey");

        ImageView poisson = new ImageView(new Image("poissons\\poisson1"));

        Label nom1 = new Label("1");
        Label nom2 = new Label("2");
        Label desc = new Label("Gordon Ramsey");

        Button button = new Button("3");
        button.setOnAction(event -> {
            cuurentPlan = Plan.ACCUEIL;
            addAll();
        });

        vBox.getChildren().addAll(titre, poisson, button, nom1, nom2, desc);
        root.getChildren().add(vBox);
    }
}
