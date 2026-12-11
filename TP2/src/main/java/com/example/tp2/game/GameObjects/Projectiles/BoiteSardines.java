package com.example.tp2.game.GameObjects.Projectiles;

import com.example.tp2.game.GameController;
import com.example.tp2.game.GameObjects.GameObject;
import com.example.tp2.game.MainJavaFX;
import javafx.geometry.Point2D;

public class BoiteSardines extends Projectile {
    private final int CHARGE = 900;
    public BoiteSardines(Point2D position, GameController controller, GameObject whatFiredIt) {
        super(position, controller, "sardines.png", whatFiredIt);
        this.velocite = new Point2D(0,0);
        this.velociteMax = 400;
        this.acceleration = new Point2D(0,0);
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

    @Override
    public void checkForDespawn() {
        super.checkForDespawn();
        if (position.getX() + taille.getX() < camera.getX()) {
            flagForDespawn();
        }
    }
}