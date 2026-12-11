package com.example.tp2.game.GameObjects;

import com.example.tp2.game.Collidable;
import com.example.tp2.game.Hitbox;
import com.example.tp2.game.MainJavaFX;
import com.example.tp2.game.types.Projectiles;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.Random;

public class Baril extends GameObject implements Collidable {
    private static final double periode = 3;
    private Random random = new Random();
    private boolean estOuvert = false;
    private double lifespan;

    public Projectiles ouvrir(Projectiles currentProjectile) {
        estOuvert = true;
        this.image = new Image("baril-ouvert.png");
        return Projectiles.getNewRandomProjectile(currentProjectile);
    }

    public Baril() {
        reset();
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), 0);
        this.velocite = new Point2D(0, 0);
        this.velociteMax = -1;
        this.acceleration = new Point2D(0, 0);
    }

    public void reset() {
        this.lifespan = 0;
        this.image = new Image("baril.png");
        position = new Point2D(MainJavaFX.getLevelWidth() * (random.nextDouble(1, 4) / 5), 0);
        estOuvert = false;
    }

    @Override
    protected double updateYPos(double deltaTime) {
        lifespan += deltaTime;
        return ((MainJavaFX.getLevelHeight() - taille.getY()) / 2) * Math.sin(2 * Math.PI * lifespan / periode) + ((MainJavaFX.getLevelHeight() - taille.getY()) / 2);
    }

    @Override
    public void manageCollision(GameObject otherObject) {
        if (otherObject instanceof Joueur && !estOuvert) {
            var newProjectile = this.ouvrir(controller.getCurrentProjectileType());
            controller.updateProjectileType(newProjectile);
        }
    }
}
