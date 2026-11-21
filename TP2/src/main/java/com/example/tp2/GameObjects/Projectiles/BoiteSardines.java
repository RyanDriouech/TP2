package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.GameController;
import com.example.tp2.GameObjects.GameObject;
import com.example.tp2.MainJavaFX;
import javafx.geometry.Point2D;

public class BoiteSardines extends ChargedProjectile {
    public BoiteSardines(Point2D position, GameController controller, GameObject whatFiredIt) {
        super(position, "sardines.png", whatFiredIt);
        this.velocite = new Point2D(0,0);
        this.VELOCITE_MAX = 400;
        this.acceleration = new Point2D(0,0);
        this.controller = controller;
    }
}