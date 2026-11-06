package com.example.tp2;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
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

    public String[] plans = {"menu", "gameplay"};

    @Override
    public void start(Stage stage) throws IOException {
        addAll();

        AnimationTimer timer = new AnimationTimer() {
            long lastTime = System.nanoTime();

            @Override
            public void handle(long now) {
                double deltaTemps = (now - lastTime) * 1e-9;

                actionContext.clearRect(0, 0, WIDTH, HEIGHT);
                
                controller.nextTick(deltaTemps, actionContext);
                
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
     * Ajoute tous les composants à la fenêtre
     */
    public void addAll() {
        root.getChildren().add(bgCanvas);
        root.getChildren().add(actionCanvas);

        bgContext.setFill(Color.BLUE);
        bgContext.fillRect(0, 0, WIDTH, HEIGHT);
        //ImageView background = new ImageView(new Image(""));
    }
}
