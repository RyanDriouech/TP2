package com.example.tp2.game.GameObjects.Projectiles;

import com.example.tp2.game.GameController;
import com.example.tp2.game.GameObjects.DamageableObject;
import com.example.tp2.game.GameObjects.GameObject;
import com.example.tp2.game.GameObjects.Enemies.UBoat;
import com.example.tp2.game.MainJavaFX;
import com.example.tp2.game.UtilitairesDessins;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

public class MagneticTorpedo extends Torpedo {
    private final int CHARGE = 900;

    public MagneticTorpedo(Point2D position, GameController controller, GameObject whatFiredIt) {
        super(position, controller, "magneticTorpedo.png", whatFiredIt);
        this.velocite = new Point2D(300, 0);
        this.secondsOfInvul = 2;
        if (whatFiredIt.getClass().equals(UBoat.class)) this.velocite = this.velocite.multiply(-1);
        this.velociteMax = 300;
        this.acceleration = new Point2D(0, 0);
        this.controller = controller;
        this.damage = 34;
    }

    @Override
    public void draw(GraphicsContext context) {
        this.angle = -Math.toDegrees(Math.atan2(velocite.getY(), velocite.getX())) + 180;
        UtilitairesDessins.drawRotatedImage(context, image, position.getX(), position.getY(), angle);
    }

    @Override
    public void updatePhysics(double deltaTemps) {
        var elecField = controller.getPlayerElectricalField(position);
        acceleration = elecField.multiply(CHARGE);
        super.updatePhysics(deltaTemps);
    }

    @Override
    protected void dealDamage(DamageableObject damageableObject) {
        detonate(controller,2, secondsOfInvul);
    }

    @Override
    public void checkForDespawn() {
        if (
            getEndPosition().getX() < camera.getX() ||
            getEndPosition().getY() < camera.getY() ||
            getEndPosition().getY() > MainJavaFX.SCREEN_HEIGHT
        ) {
            flagForDespawn();
        }
    }
}