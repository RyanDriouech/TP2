package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.GameController;
import com.example.tp2.GameObjects.GameObject;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

public class MagneticTorpedo extends ChargedProjectile {
    public MagneticTorpedo(Point2D position, GameController controller, GameObject whatFiredIt) {
        super(position, "magneticTorpedo.png", whatFiredIt, 70*4, 6*4);
        this.velocite = new Point2D(0,0);
        this.VELOCITE_MAX = 600;
        this.acceleration = new Point2D(0,0);
        this.controller = controller;
    }

    @Override
    public void draw(GraphicsContext context) {
        context.save();

        var centerX = position.getX() + taille.getX() / 2.0;
        var centerY = position.getY() + taille.getY() / 2.0;
        var angleRadians = Math.atan2(velocite.getY(), velocite.getX());
        var angleDegrees = Math.toDegrees(angleRadians);

        context.translate(centerX, centerY);
        context.rotate(angleDegrees);
        context.scale(-1, 1);

        context.drawImage(image, -taille.getX() / 2.0, -taille.getY() / 2.0);

        context.restore();
    }
}