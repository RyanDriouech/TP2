package com.example.tp2.game.GameObjects.Enemies;

import com.example.tp2.game.*;
import com.example.tp2.game.GameObjects.GameObject;
import com.example.tp2.game.GameObjects.Joueur;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

import java.util.Random;

public class EnemyFish extends Enemy implements Despawnable {
    private final double MIN_HEIGHT = 50, MAX_HEIGHT = 120;
    private final double WIDTH_TO_HEIGHT_RATIO = 120.0 / 104;
    protected double DAMAGE = 25;
    private final double SECONDS_OF_INVUL = 2;
    protected Point2D hookPos;
    protected boolean isHooked = false;
    protected boolean isPulled = false;
    protected boolean isCaptured = false;//by the net
    protected boolean isThrown = false;
    protected GameObject captor;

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

    public void gettingCaptured(GameObject captor) {
        if (this.captor != null) {
            return;
        }

        this.captor = captor;
        isCaptured = true;
    }

    public void gettingThrown() {
        isThrown = true;
    }

    @Override
    protected double updateXPos(double deltaTime) {
        if (!isCaptured) return super.updateXPos(deltaTime);

        return captor.getCenterPosition().subtract(taille.multiply(0.5)).getX();
    }

    @Override
    protected double updateYPos(double deltaTime) {
        if (!isCaptured) return super.updateYPos(deltaTime);

        return captor.getCenterPosition().subtract(taille.multiply(0.5)).getY();
    }

    @Override
    public void draw(GraphicsContext context) {
        if (image == null) {
            this.image = ResourcesManager.getFish(taille.getX(), taille.getY());
        }
        super.draw(context);
    }

    @Override
    public void manageCollision(GameObject otherObject) {
        if (otherObject instanceof Joueur) {
            if (!isCaptured) {
                controller.getJoueur().takeDamage(DAMAGE, SECONDS_OF_INVUL);
            }
        }

        if (otherObject instanceof EnemyFish enemyFish && isThrown) {
            enemyFish.flagForDespawn();
        }
    }

    @Override
    public void checkForDespawn() {
        if (
                getEndPosition().getX() < camera.getX() ||
                getEndPosition().getY() < camera.getY()
        ) {
            flagForDespawn();
        }
        if (isHooked && hookPos.getY() < camera.getY()) {
            position = new Point2D(hookPos.getX(), position.getY()-10);
            isPulled = true;
        }
    }
}
