package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.*;
import com.example.tp2.GameObjects.GameObject;
import javafx.geometry.Point2D;

import java.util.Random;

public class Bullet extends Projectile implements Explodable {
    private double detonationDistance;
    private double explosivePower = 50;

    private Point2D spawnPosiiton;

    public Bullet(Point2D spawnPosition, GameController controller, GameObject whatFiredIt) {
        super(spawnPosition, controller, "bullet.png", whatFiredIt);

        this.spawnPosiiton = spawnPosition;
        this.image = ResourcesManager.getResizedImageFromPackage("/projectiles/bullet.png", 40, 10);
        this.taille = new Point2D(image.getWidth(), image.getHeight());

        var diffX = controller.getJoueur().getCenterPosition().getX() - this.getCenterPosition().getX();
        var diffY = controller.getJoueur().getCenterPosition().getY() - this.getCenterPosition().getY();
        var bulletSpeed = 1500;

        var rng = new Random();

        this.angle = Math.toDegrees(Math.atan2(diffY, diffX)) + rng.nextDouble(-5, 5);

        var radAngle = Math.toRadians(this.angle);

        this.velocite = new Point2D(
                Math.cos(radAngle) * bulletSpeed,
                Math.sin(radAngle) * bulletSpeed
        );

        this.angle *= -1;
        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), angle);

        this.damage = 10;
        this.secondsOfInvul = 0.5;

        var dist = controller.getJoueur().getCenterPosition().distance(this.getCenterPosition());
        this.detonationDistance = dist + rng.nextDouble(-dist * 0.05, dist * 0.05);
    }

    @Override
    public Point2D calculateWarheadPosition() {
        return getCenterPosition();
    }

    @Override
    public double getExplosivePower() {
        return explosivePower;
    }

    @Override
    public double getDamage() {
        return damage;
    }

    @Override
    public void checkForDespawn() {
        if (this.spawnPosiiton.distance(position) >= detonationDistance) {
            detonate(controller, 0.5, 0.5);
        }

        if (getEndPosition().getY() > MainJavaFX.SCREEN_HEIGHT + 10 || getEndPosition().getX() < camera.getX() + 10) {
            controller.deleteObject(this);
        }
    }
}
