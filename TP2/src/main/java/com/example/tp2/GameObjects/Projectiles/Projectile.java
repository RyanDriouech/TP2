package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.Collidable;
import com.example.tp2.Despawnable;
import com.example.tp2.GameObjects.*;
import com.example.tp2.ResourcesManager;
import javafx.geometry.Point2D;

public class Projectile extends GameObject implements Collidable, Despawnable {
    protected GameObject whatFiredIt;
    protected double damage = 1;
    protected double secondsOfInvul = 0;

    public Projectile(Point2D spawnPosition, String URL, GameObject whatFiredIt) {
        this.image = ResourcesManager.getImageFromPackage("/projectiles/" + URL);
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.position = new Point2D(spawnPosition.getX() - taille.getY() / 2, spawnPosition.getY() - taille.getY() / 2);
        this.velocite = new Point2D(500, 0);
        this.VELOCITE_MAX = -1;
        this.acceleration = new Point2D(0, 0);
        this.whatFiredIt = whatFiredIt;
    }

    public Projectile(Point2D spawnPosition, String URL, GameObject whatFiredIt, double xSize, double ySize) {
        this.image = ResourcesManager.getResizedImageFromPackage("/projectiles/" + URL, xSize, ySize);
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.position = new Point2D(spawnPosition.getX() - taille.getY() / 2, spawnPosition.getY() - taille.getY() / 2);
        this.velocite = new Point2D(500, 0);
        this.VELOCITE_MAX = -1;
        this.acceleration = new Point2D(0, 0);
        this.whatFiredIt = whatFiredIt;
    }

    public void dealDamage(DamageableObject object) {
        if (object instanceof Joueur joueur) {
            joueur.takeDamage(this.damage, this.secondsOfInvul);
        } else if (object instanceof EnemyFish enemyFish) {
            damageEnemyFish(enemyFish);
        } else if (object instanceof UBoat uBoat) {
            damageUBoat(uBoat);
        }
    }

    public void damageEnemyFish(EnemyFish enemyFish) {
        controller.deleteObject(enemyFish);
    }

    public void damageUBoat(UBoat uBoat) {
        uBoat.takeDamage(this.damage, this.secondsOfInvul);
        controller.deleteObject(this);
    }

    @Override
    public void manageCollision(GameObject otherObject) {
        if (whatFiredIt.getClass().getSuperclass() == otherObject.getClass().getSuperclass()) { return; }
        if (!(otherObject instanceof DamageableObject damageableObject)) { return; }

        dealDamage(damageableObject);
    }

    @Override
    public void checkForDespawn() {

    }
}