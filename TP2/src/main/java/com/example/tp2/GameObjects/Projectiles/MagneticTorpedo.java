package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.GameController;
import com.example.tp2.GameObjects.GameObject;
import com.example.tp2.GameObjects.UBoat;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

public class MagneticTorpedo extends ChargedProjectile {
    private double maxYSpeed;

    public MagneticTorpedo(Point2D position, GameController controller, GameObject whatFiredIt) {
        super(position, "magneticTorpedo.png", whatFiredIt);
        this.velocite = new Point2D(300, 0);
        if (whatFiredIt.getClass().equals(UBoat.class)) this.velocite = this.velocite.multiply(-1);
        this.VELOCITE_MAX = 500;
        this.acceleration = new Point2D(0, 0);
        this.controller = controller;
        this.damage = 50;
        calculateMaxYSpeed();
    }

    @Override
    public void updateVelocity(double deltaTime) {
        var currentXSpeed = velocite.getX();
        super.updateVelocity(deltaTime);
        velocite = new Point2D(currentXSpeed, velocite.getY());
    }

    @Override
    public void draw(GraphicsContext context) {
        if (velocite.getX() >= 0) {
            context.drawImage(image, position.getX() + taille.getX(), position.getY(), -taille.getX(), taille.getY());
        } else {
            super.draw(context);
        }
    }

    public void calculateMaxYSpeed() {
        this.maxYSpeed = Math.sqrt(Math.pow(velocite.getX(), 2) + Math.pow(VELOCITE_MAX, 2));
    }

    @Override
    public void updatePhysics(double deltaTemps) {
        var elecField = controller.getPlayerElectricalField(position);
        acceleration = elecField.multiply(CHARGE);
        super.updatePhysics(deltaTemps);
    }
}