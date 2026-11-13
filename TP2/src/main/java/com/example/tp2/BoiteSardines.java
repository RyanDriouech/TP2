package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;

public class BoiteSardines extends Projectile {
    private final double CHARGE = 900;

    public BoiteSardines(Point2D position, GameController controller) {
        this(position);
        this.controller = controller;
    }

    public BoiteSardines(Point2D position) {
        super(position, "sardines.png");
        this.velocite = new Point2D(0,0);
        this.VELOCITE_MAX = new Point2D(400, 400);
        this.acceleration = new Point2D(0,0);
    }

    @Override
    protected void updatePhysics(double deltaTemps) {
        Point2D elecField = controller.getElectricalField(position);
        acceleration = elecField.multiply(CHARGE);
        super.updatePhysics(deltaTemps);
    }
}