package com.example.tp2.GameObjects;

import com.example.tp2.MainJavaFX;
import com.example.tp2.ResourcesManager;
import javafx.geometry.Point2D;

import java.util.Random;

public class Enemy extends GameObject {
    private final double MIN_HEIGHT = 50, MAX_HEIGHT = 120;
    private final double WIDTH_TO_HEIGHT_RATIO = 120.0 / 104;
    private final double DAMAGE = 25;
    private final double CHARGE = -900;

    private Point2D hookPos;

    private boolean isHooked = false;

    public Enemy(double levelNumber, double cameraPositionX) {
        var rng = new Random();

        var tailleY =  rng.nextDouble(MIN_HEIGHT, MAX_HEIGHT);
        this.taille = new Point2D(
                tailleY * WIDTH_TO_HEIGHT_RATIO,
                tailleY
        );

        this.position = new Point2D(
                MainJavaFX.SCREEN_WIDTH - 10 + cameraPositionX,
                rng.nextDouble(MainJavaFX.SCREEN_HEIGHT / 5, MainJavaFX.SCREEN_HEIGHT * 4 / 5)
        );

        this.velocite = new Point2D(
                -100 * Math.pow(levelNumber, 0.33) - 200,
                rng.nextDouble(-100, 100)
        );

        this.acceleration = new Point2D(-500,0);

        this.image = ResourcesManager.getFish(taille.getX(), tailleY);
    }

    public double getDAMAGE() {
        return this.DAMAGE;
    }

    public double getCHARGE() {
        return this.CHARGE;
    }

    public void gettingHooked(Point2D position) {
        isHooked = true;
        hookPos = position;
    }

    @Override
    protected double updateXPos(double deltaTime) {
        if (!isHooked) {
            return super.updateXPos(deltaTime);
        } else {
            return hookPos.getX();
        }
    }

    @Override
    protected double updateYPos(double deltaTime) {
        if (!isHooked) {
            return super.updateYPos(deltaTime);
        } else {
            return hookPos.getY();
        }
    }
}
