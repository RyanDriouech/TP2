package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;

public class EtoileDeMer extends Projectile {

    public EtoileDeMer(Point2D position) {
        super(position);
    }

    public EtoileDeMer(Point2D position, Point2D taille, Color color) {
        super(position, taille, color);
    }
}
