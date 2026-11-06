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

/**
 * Comment Test
 */
public class MainJavaFX extends Application {
    public static final double WIDTH = 1000, HEIGHT = 750;

    @Override
    public void start(Stage stage) throws IOException {
        Pane root = new Pane();
        Scene scene = new Scene(root, 1000, 750);
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        root.getChildren().add(canvas);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        Fish fish = new Fish();

        AnimationTimer timer = new AnimationTimer() {
            long lastTime = System.nanoTime();

            @Override
            public void handle(long now) {
                double deltaTemps = (now - lastTime) * 1e-9;
                fish.update(deltaTemps);

                gc.setFill(Color.color(0, 0.5, 0.9d));
                gc.fillRect(0, 0, WIDTH, HEIGHT);

                fish.draw(gc);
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
}
