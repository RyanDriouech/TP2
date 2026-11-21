package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.GameObjects.GameObject;
import com.example.tp2.MainJavaFX;
import javafx.geometry.Point2D;

public abstract class ChargedProjectile extends Projectile {
    protected final double CHARGE = 900;

    public ChargedProjectile(Point2D spawnPosition, String URL, GameObject whatFiredIt) {
        super(spawnPosition, URL, whatFiredIt);
    }

    @Override
    public void updatePhysics(double deltaTemps) {
        var elecField = controller.getElectricalField(position);
        acceleration = elecField.multiply(CHARGE);
        super.updatePhysics(deltaTemps);
    }

    @Override
    protected double updateYPos(double deltaTime) {
        var newYPos = super.updateYPos(deltaTime);
        return Math.clamp(newYPos, 0, MainJavaFX.LEVEL_HEIGHT - taille.getY());
    }

    @Override
    protected void updateVelocity() {
        super.updateVelocity();
        var newYSpeed = position.getY() <= 0 || position.getY() >= MainJavaFX.LEVEL_HEIGHT - taille.getY() ?
                -velocite.getY() :
                velocite.getY();
        velocite = new Point2D(velocite.getX(), newYSpeed);
    }
}
