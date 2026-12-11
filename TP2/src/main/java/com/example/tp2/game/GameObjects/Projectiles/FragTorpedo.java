package com.example.tp2.game.GameObjects.Projectiles;

import com.example.tp2.game.GameController;
import com.example.tp2.game.GameObjects.DamageableObject;
import com.example.tp2.game.GameObjects.GameObject;
import com.example.tp2.game.MainJavaFX;
import javafx.geometry.Point2D;

public class FragTorpedo extends Torpedo {
    public FragTorpedo(Point2D position, GameController controller, GameObject whatFiredIt) {
        super(position, controller, "fragTorpedo.png", whatFiredIt);
        this.secondsOfInvul = 2;
        this.velocite = new Point2D(-400,0);
        this.velociteMax = 400;
        this.acceleration = new Point2D(0,0);
        this.controller = controller;
        this.damage = 50;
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
