package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.Explodable;
import com.example.tp2.GameController;
import com.example.tp2.GameObjects.GameObject;
import javafx.geometry.Point2D;

public class Torpedo extends Projectile implements Explodable {
    private Point2D explosivePosition = new Point2D(15, 11);

    public Torpedo(Point2D spawnPosition, GameController controller, String URL, GameObject whatFiredIt) {
        super(spawnPosition, controller, URL, whatFiredIt);
    }

    @Override
    public Point2D calculateWarheadPosition() {
        return null;
    }

    @Override
    public double getExplosivePower() {
        return 0;
    }

    @Override
    public double getDamage() {
        return 0;
    }
}
