package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.GameController;
import com.example.tp2.GameObjects.GameObject;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

public class MagneticTorpedo extends ChargedProjectile {
    private double maxYSpeed;

    public MagneticTorpedo(Point2D position, GameController controller, GameObject whatFiredIt) {
        super(position, "magneticTorpedo.png", whatFiredIt);
        this.velocite = new Point2D(600, 0);
        this.VELOCITE_MAX = 800;
        this.acceleration = new Point2D(0, 0);
        this.controller = controller;
        calculateMaxYSpeed();
    }

    @Override
    public void updateVelocity() {
        velocite = new Point2D(
                velocite.getX(),
                Math.clamp(velocite.getY(), -maxYSpeed, maxYSpeed)
        );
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
}