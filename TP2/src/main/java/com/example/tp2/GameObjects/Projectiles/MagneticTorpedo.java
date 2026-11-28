package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.GameController;
import com.example.tp2.GameObjects.GameObject;
import com.example.tp2.GameObjects.UBoat;
import com.example.tp2.UtilitairesDessins;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

public class MagneticTorpedo extends Torpedo {
    private final int CHARGE = 900;

    public MagneticTorpedo(Point2D position, GameController controller, GameObject whatFiredIt) {
        super(position, controller, "magneticTorpedo.png", whatFiredIt);
        this.velocite = new Point2D(300, 0);
        this.secondsOfInvul = 2;
        if (whatFiredIt.getClass().equals(UBoat.class)) this.velocite = this.velocite.multiply(-1);
        this.VELOCITE_MAX = 500;
        this.acceleration = new Point2D(0, 0);
        this.controller = controller;
        this.damage = 50;
    }

    @Override
    public void draw(GraphicsContext context) {
        angle = -Math.toDegrees(Math.atan2(velocite.getY(), velocite.getX())) + 180;
        System.out.println(angle);
        UtilitairesDessins.drawRotatedImage(context, image, position.getX(), position.getY(), angle);
    }

    @Override
    public void updatePhysics(double deltaTemps) {
        var elecField = controller.getPlayerElectricalField(position);
        acceleration = elecField.multiply(CHARGE);
        super.updatePhysics(deltaTemps);
    }

    @Override
    public Point2D calculateWarheadPosition() {
        return null;
    }

    @Override
    public double getExplosivePower() {
        return 0;
    }

    @Override
    public double getDamage() {
        return 0;
    }
}