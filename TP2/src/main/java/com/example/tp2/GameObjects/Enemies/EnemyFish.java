package com.example.tp2.GameObjects.Enemies;

import com.example.tp2.*;
import com.example.tp2.GameObjects.GameObject;
import com.example.tp2.GameObjects.Joueur;
import javafx.geometry.Point2D;

import java.util.Random;

public class EnemyFish extends Enemy implements Despawnable {
    private final double MIN_HEIGHT = 50, MAX_HEIGHT = 120;
    private final double WIDTH_TO_HEIGHT_RATIO = 120.0 / 104;
    private final double DAMAGE = 25;
    private final double SECONDS_OF_INVUL = 2;
    protected Point2D hookPos;
    protected boolean isHooked = false;
    protected boolean isPulled = false;

    public EnemyFish(double levelNumber, double cameraPositionX, GameController controller) {
        var rng = new Random();
        var tailleY = rng.nextDouble(MIN_HEIGHT, MAX_HEIGHT);
        this.taille = new Point2D(
                tailleY * WIDTH_TO_HEIGHT_RATIO,
                tailleY
        );
        this.position = new Point2D(
                MainJavaFX.SCREEN_WIDTH - 10 + cameraPositionX,
                rng.nextDouble(MainJavaFX.SCREEN_HEIGHT / 5, MainJavaFX.SCREEN_HEIGHT * 4 / 5)
        );
        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), 0);
        this.velocite = new Point2D(
                -100 * Math.pow(levelNumber, 0.33) - 200,
                rng.nextDouble(-100, 100)
        );
        this.acceleration = new Point2D(-500, 0);
        this.image = ResourcesManager.getFish(taille.getX(), tailleY);
        this.controller = controller;
        this.maxHealth = 1;
        this.camera = controller.getCamera();
    }

    public double getDAMAGE() {
        return this.DAMAGE;
    }

    public void gettingHooked(Point2D position) {
        isHooked = true;
        hookPos = position;
    }

    @Override
    protected double updateXPos(double deltaTime) {
        if (!isHooked) {
            return super.updateXPos(deltaTime);
        } else if (!isPulled) {
            return hookPos.getX();
        }
        return position.getX();
    }

    @Override
    protected double updateYPos(double deltaTime) {
        if (!isHooked) {
            return super.updateYPos(deltaTime);
        } else if (!isPulled) {
            return hookPos.getY();
        }
        return position.getY();
    }

    @Override
    public void manageCollision(GameObject otherObject) {
        if (otherObject instanceof Joueur) {
            controller.getJoueur().takeDamage(DAMAGE, SECONDS_OF_INVUL);
        }
    }

    @Override
    public void checkForDespawn() {
        if (
                getEndPosition().getX() < camera.getX() ||
                getEndPosition().getY() < camera.getY()
        ) {
            controller.deleteObject(this);
        }
        if (isHooked && hookPos.getY() < camera.getY()) {
            position = new Point2D(hookPos.getX(), position.getY()-10);
            isPulled = true;
        }
    }
}
