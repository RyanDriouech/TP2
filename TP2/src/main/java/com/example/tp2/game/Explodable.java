package com.example.tp2.game;

import com.example.tp2.game.GameObjects.Explosion;
import com.example.tp2.game.GameObjects.GameObject;
import javafx.geometry.Point2D;

public interface Explodable {
    default void detonate(GameController controller, double lifeDuration, double secondsOfInvul) {
        if (!(this instanceof GameObject gameObject)) {
            System.out.println("This interface is only applicable to GameObjects.");
            return;
        }

        var explosion = new Explosion(
                calculateWarheadPosition(),
                getExplosivePower(),
                getDamage(),
                lifeDuration,
                secondsOfInvul
        );

        gameObject.flagForDespawn();
        controller.addObject(explosion);
    }

    Point2D calculateWarheadPosition();

    double getExplosivePower();

    double getDamage();
}