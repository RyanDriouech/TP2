package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.GameController;
import com.example.tp2.GameObjects.GameObject;
import javafx.geometry.Point2D;

public abstract class ChargedProjectile extends Projectile {
    protected final double CHARGE = 900;

    public ChargedProjectile(Point2D spawnPosition, GameController controller, String URL, GameObject whatFiredIt) {
        super(spawnPosition, controller, URL, whatFiredIt);
    }
}
