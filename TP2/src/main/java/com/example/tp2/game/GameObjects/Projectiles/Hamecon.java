package com.example.tp2.game.GameObjects.Projectiles;

import com.example.tp2.game.GameController;
import com.example.tp2.game.GameObjects.Enemies.EnemyFish;
import com.example.tp2.game.GameObjects.GameObject;
import com.example.tp2.game.UtilitairesDessins;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;

public class Hamecon extends Projectile {
    private static int YROTATION = 0;
    private Point2D positionInitial;
    private Point2D centerOfRotation;
    private double lifespan;
    private ArrayList<EnemyFish> capturedFish = new ArrayList<>();

    private boolean isHooking = false;

    public Hamecon(Point2D spawnPosition, GameController controller, GameObject whatFiredIt) {
        super(spawnPosition, controller, "hamecon.png", whatFiredIt);
        this.positionInitial = spawnPosition;
        this.centerOfRotation = new Point2D(spawnPosition.getX(), YROTATION);
        this.velocite = new Point2D(1000, 0);
        this.acceleration = new Point2D(-10, 0);
        this.angle = 270;
    }

    @Override
    protected double updateXPos(double deltaTime) {
        if (!isHooking) {
            return positionInitial.distance(centerOfRotation) * Math.cos(Math.toRadians(angle)) + positionInitial.getX();
        } else {
            return positionInitial.getX() * (1 - lifespan) + centerOfRotation.getX();
        }
    }

    @Override
    protected double updateYPos(double deltaTime) {
        if (!isHooking) {
            return positionInitial.distance(centerOfRotation) * -Math.sin(Math.toRadians(angle));
        } else {
            return positionInitial.getY() * (1 - lifespan) + centerOfRotation.getY();
        }
    }

    @Override
    protected void updateAngle(double deltaTime) {
        lifespan += deltaTime;
        if (!isHooking) {
            angle = Math.toDegrees(2 * lifespan + (3 * Math.PI / 2));
        }
    }

    @Override
    protected void damageEnemyFish(EnemyFish enemyFish) {
        hookFish();
        capturedFish.add(enemyFish);
        enemyFish.gettingCaptured(this);
    }

    public void hookFish() {
        if (!isHooking) {
            positionInitial = new Point2D(position.getX()-centerOfRotation.getX(), position.getY()-centerOfRotation.getY());
            lifespan = 0;
            isHooking = true;
        }
    }

    @Override
    public void draw(GraphicsContext context) {
        context.setStroke(Color.BROWN);
        context.strokeLine(centerOfRotation.getX(), centerOfRotation.getY(), position.getX(), position.getY());
        UtilitairesDessins.drawRotatedImage(context, image, position.getX(), position.getY(), 36, 36, angle+45);
    }

    @Override
    public void checkForDespawn() {
        if (position.getY() + taille.getY() < camera.getY()) {
            flagForDespawn();
        }
    }

    @Override
    public void flagForDespawn() {
        super.flagForDespawn();
        for (EnemyFish fish : capturedFish) {
            fish.flagForDespawn();
        }
    }
}
