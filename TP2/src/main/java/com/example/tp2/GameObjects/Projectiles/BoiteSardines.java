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

    @Override
    protected void updateVelocity(double deltaTemps) {
        super.updateVelocity(deltaTemps);
        var newYSpeed = position.getY() <= 0 || position.getY() >= MainJavaFX.levelHeight - taille.getY() ?
                -velocite.getY() :
                velocite.getY();
        velocite = new Point2D(velocite.getX(), newYSpeed);
    }

    @Override
    protected double updateYPos(double deltaTime) {
        var newYPos = super.updateYPos(deltaTime);
        return Math.clamp(newYPos, 0, MainJavaFX.levelHeight - taille.getY());
    }

    @Override
    public void updatePhysics(double deltaTemps) {
        var elecField = controller.getElectricalField(position);
        acceleration = elecField.multiply(CHARGE);
        super.updatePhysics(deltaTemps);
    }
}