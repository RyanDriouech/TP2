package com.example.tp2.game.GameObjects.Projectiles;

import com.example.tp2.game.Explodable;
import com.example.tp2.game.GameController;
import com.example.tp2.game.GameObjects.GameObject;
import javafx.geometry.Point2D;

public abstract class Torpedo extends Projectile implements Explodable {
    protected double explosivePower = 300;

    public Torpedo(Point2D spawnPosition, GameController controller, String URL, GameObject whatFiredIt) {
        super(spawnPosition, controller, URL, whatFiredIt);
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
}
