package com.example.tp2.game.GameObjects;

import com.example.tp2.game.Collidable;
import com.example.tp2.game.Despawnable;
import com.example.tp2.game.Hitbox;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class Explosion extends GameObject implements Despawnable, Collidable {
    private double lifespan = 0;
    private double lifeDuration;
    private double damage;
    private double secondsOfInvul;

    public Explosion(Point2D position, double size, double damage, double lifeDuration, double secondsOfInvul) {
        this.velocite = new Point2D(0, 0);
        this.acceleration = new Point2D(0, 0);
        this.image = new Image("explosion.png", size, size, false, true);
        this.taille = new Point2D(size, size);
        this.position = position.subtract(taille.multiply(0.5));
        this.damage = damage;
        this.hitbox = new Hitbox(this.position.getX(), this.position.getY(), taille.getX(), taille.getY(), 0);
        this.secondsOfInvul = secondsOfInvul;
        this.lifeDuration = lifeDuration;
    }

    @Override
    public void updatePhysics(double deltaTemps) {
        lifespan += deltaTemps;
        super.updatePhysics(deltaTemps);
    }

    @Override
    public void draw(GraphicsContext context) {
        context.setGlobalAlpha(Math.clamp((lifeDuration - lifespan) / lifeDuration, 0, 1));
        super.draw(context);
        context.setGlobalAlpha(1);
    }

    @Override
    public void manageCollision(GameObject otherObject) {
        if (otherObject instanceof Joueur joueur) {
            joueur.takeDamage(damage, secondsOfInvul);
        }
    }

    @Override
    public void checkForDespawn() {
        if (lifespan >= lifeDuration) {
            flagForDespawn();
        }
    }
}
