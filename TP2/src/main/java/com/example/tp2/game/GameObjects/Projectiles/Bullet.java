package com.example.tp2.game.GameObjects.Projectiles;

import com.example.tp2.game.GameController;
import com.example.tp2.game.GameObjects.GameObject;
import com.example.tp2.game.Hitbox;
import com.example.tp2.game.MainJavaFX;
import com.example.tp2.game.ResourcesManager;
import javafx.geometry.Point2D;

import java.util.Random;

public class Bullet extends Projectile {
    public Bullet(Point2D spawnPosition, GameController controller, GameObject whatFiredIt) {
        super(spawnPosition, controller, "bullet.png", whatFiredIt);

        this.image = ResourcesManager.getResizedImageFromPackage("/projectiles/bullet.png", 20, 5);
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        velociteMax = 1500;

        setUpVitesse();

        this.damage = 5;
        this.secondsOfInvul = 0.05;
    }

    protected void setUpVitesse() {
        var diffX = controller.getJoueur().getCenterPosition().getX() - this.getCenterPosition().getX();
        var diffY = controller.getJoueur().getCenterPosition().getY() - this.getCenterPosition().getY();

        var rng = new Random();

        this.angle = Math.toDegrees(Math.atan2(diffY, diffX)) + rng.nextDouble(-2, 2);

        var radAngle = Math.toRadians(this.angle);

        this.velocite = new Point2D(
                Math.cos(radAngle) * velociteMax,
                Math.sin(radAngle) * velociteMax
        );

        this.angle *= -1;
        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), angle);
    }

    @Override
    public void checkForDespawn() {
        if (
            getEndPosition().getY() > MainJavaFX.SCREEN_HEIGHT ||
            getEndPosition().getX() < camera.getX()
        ) {
            flagForDespawn();
        }
    }
}
