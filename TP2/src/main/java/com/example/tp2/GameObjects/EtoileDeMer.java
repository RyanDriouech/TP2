package com.example.tp2.GameObjects;

import javafx.geometry.Point2D;

public class EtoileDeMer extends Projectile {
    public EtoileDeMer(Point2D position) {
        super(position, "etoile.png");
        this.velocite = new Point2D(800, 0);
    }
}
