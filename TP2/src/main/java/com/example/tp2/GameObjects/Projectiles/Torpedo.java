package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.Explodable;
import com.example.tp2.GameController;
import com.example.tp2.GameObjects.DamageableObject;
import com.example.tp2.GameObjects.GameObject;
import com.example.tp2.GameObjects.Joueur;
import javafx.geometry.Point2D;

public abstract class Torpedo extends Projectile implements Explodable {
    protected double explosivePower = 300;
    protected final double DAMAGE = 50;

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
        return DAMAGE;
    }
}
