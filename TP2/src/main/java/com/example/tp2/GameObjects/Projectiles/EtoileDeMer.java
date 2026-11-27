package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.GameController;
import com.example.tp2.GameObjects.GameObject;
import javafx.geometry.Point2D;

public class EtoileDeMer extends Projectile {
    public EtoileDeMer(Point2D position, GameController controller, GameObject whatFiredIt) {
        super(position, controller, "etoile.png", whatFiredIt);
        this.velocite = new Point2D(800, 0);
    }
}
