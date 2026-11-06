package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;

public class BoiteSardines extends Projectile {

    public BoiteSardines(Point2D position) {
        super(position);
    }

    public BoiteSardines(Point2D position, Point2D taille, Color color) {
        super(position, taille, color);
    }
}