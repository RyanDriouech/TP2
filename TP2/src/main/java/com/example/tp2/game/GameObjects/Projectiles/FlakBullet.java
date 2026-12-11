package com.example.tp2.game.GameObjects.Projectiles;

import com.example.tp2.game.Explodable;
import com.example.tp2.game.GameController;
import com.example.tp2.game.GameObjects.GameObject;
import com.example.tp2.game.Hitbox;
import com.example.tp2.game.ResourcesManager;
import javafx.geometry.Point2D;

import java.util.Random;

public class FlakBullet extends Bullet implements Explodable {
    private double detonationDistance;
    private double explosivePower = 50;

    private Point2D spawnPosition;

    public FlakBullet(Point2D spawnPosition, GameController controller, GameObject whatFiredIt) {
        super(spawnPosition, controller, whatFiredIt);
        velociteMax = 1000;
        this.image = ResourcesManager.getResizedImageFromPackage("/projectiles/bullet.png", 40, 10);
        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), angle);
        super.setUpVitesse();
        this.spawnPosition = spawnPosition;

        var rng = new Random();

        var dist = controller.getJoueur().getCenterPosition().distance(this.getCenterPosition());
        this.detonationDistance = dist + rng.nextDouble(-dist * 0.05, dist * 0.05);

        this.damage = 10;
        this.secondsOfInvul = 0.5;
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
        if (this.spawnPosition.distance(position) >= detonationDistance) {
            detonate(controller, 0.5, 0.5);
        }
        super.checkForDespawn();
    }
}
