package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Random;

public class Enemy extends GameObject {
    Image sprite;
    private final double MIN_HEIGHT = 50, MAX_HEIGHT = 120;
    private final double WIDTH_TO_HEIGHT_RATIO = 120.0 / 104;
    private final double DAMAGE = 25;

    public Enemy(double levelNumber) {
        var rng = new Random();

        var tailleY =  rng.nextDouble(MIN_HEIGHT, MAX_HEIGHT);
        this.taille = new Point2D(
                tailleY * WIDTH_TO_HEIGHT_RATIO,
                tailleY
        );

        this.position = new Point2D(
                MainJavaFX.SCREEN_WIDTH - 10,
                rng.nextDouble(MainJavaFX.SCREEN_HEIGHT / 5, MainJavaFX.SCREEN_HEIGHT * 4 / 5)
        );

        this.velocite = new Point2D(
                -100 * Math.pow(levelNumber, 0.33) - 200,
                rng.nextDouble(-100, 100)
        );

        this.acceleration = new Point2D(-500,0);

        this.sprite = ResourcesManager.getFish(taille.getX(), tailleY);
    }

    public double getDAMAGE() {
        return this.DAMAGE;
    }

    @Override
    public void draw(GraphicsContext context) {
        context.drawImage(sprite, position.getX(), position.getY());
    }
}
