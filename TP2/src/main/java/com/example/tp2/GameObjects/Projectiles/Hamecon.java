package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.GameController;
import com.example.tp2.GameObjects.EnemyFish;
import com.example.tp2.GameObjects.GameObject;
import com.example.tp2.UtilitairesDessins;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Hamecon extends Projectile {
    private static int YROTATION = 0;
    private Point2D positionInitial;
    private Point2D centerOfRotation;
    private double lifespan;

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
            //System.out.println("x = " + positionInitial.distance(centerOfRotation) * Math.cos(2 * lifespan + (3 * Math.PI / 2)));
            return positionInitial.distance(centerOfRotation) * Math.cos(Math.toRadians(angle)) + positionInitial.getX();
        } else {
            return positionInitial.getX() * (1 - lifespan) + centerOfRotation.getX();
        }
    }

    @Override
    protected double updateYPos(double deltaTime) {
        if (!isHooking) {
            //System.out.println(positionInitial.distance(centerOfRotation) * -Math.sin(2 * lifespan + (3 * Math.PI / 2)));
            return positionInitial.distance(centerOfRotation) * -Math.sin(Math.toRadians(angle));
        } else {
            //System.out.println(positionInitial.getY() * (1 - lifespan) + centerOfRotation.getY());
            return positionInitial.getY() * (1 - lifespan) + centerOfRotation.getY();
        }
    }

    @Override
    protected double updateAngle(double deltaTime) {
        lifespan += deltaTime;
        //System.out.println("time = "+lifespan);
        if (!isHooking) {
            angle = Math.toDegrees(2 * lifespan + (3 * Math.PI / 2));
        }
        return angle;
    }

    @Override
    public void damageEnemyFish(EnemyFish enemyFish) {
        hookFish();
        enemyFish.gettingHooked(position);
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
            controller.deleteObject(this);
        }
    }
}
