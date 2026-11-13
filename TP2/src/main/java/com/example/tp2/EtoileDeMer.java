package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class EtoileDeMer extends Projectile {
    public EtoileDeMer(Point2D position) {
        super(position, "etoile.png");
        this.velocite = new Point2D(800, 0);
    }
}
