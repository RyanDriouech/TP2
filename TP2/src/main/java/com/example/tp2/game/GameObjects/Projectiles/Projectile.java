package com.example.tp2.game.GameObjects.Projectiles;

import com.example.tp2.game.*;
import com.example.tp2.game.GameObjects.*;
import com.example.tp2.game.GameObjects.Enemies.EnemyFish;
import com.example.tp2.game.GameObjects.Enemies.Pufferfish;
import com.example.tp2.game.GameObjects.Enemies.Requin;
import com.example.tp2.game.GameObjects.Enemies.UBoat;
import javafx.geometry.Point2D;

import static com.example.tp2.game.MainJavaFX.SCREEN_WIDTH;

public class Projectile extends GameObject implements Collidable, Despawnable {
    protected GameObject whatFiredIt;
    protected double damage = 1;
    protected double secondsOfInvul = 0.1;

    public Projectile(Point2D spawnPosition, GameController controller, String URL, GameObject whatFiredIt) {
        this.image = ResourcesManager.getImageFromPackage("/projectiles/" + URL);
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.position = new Point2D(spawnPosition.getX() - taille.getY() / 2, spawnPosition.getY() - taille.getY() / 2);
        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), 0);
        this.velocite = new Point2D(500, 0);
        this.velociteMax = -1;
        this.acceleration = new Point2D(0, 0);
        this.whatFiredIt = whatFiredIt;
        this.controller = controller;
        this.camera = controller.getCamera();
    }

    protected void dealDamage(DamageableObject object) {
        if (object instanceof Joueur joueur) {
            joueur.takeDamage(this.damage, this.secondsOfInvul);
        } else if (object instanceof EnemyFish enemyFish) {
            damageEnemyFish(enemyFish);
        } else if (object instanceof UBoat uBoat) {
            damageUBoat(uBoat);
        } else if (object instanceof Requin requin) {
            damageRequin(requin);
        }
    }

    protected void damageEnemyFish(EnemyFish enemyFish) {
        if (enemyFish instanceof Pufferfish pufferfish) {
            pufferfish.takeDamage(this.damage, this.secondsOfInvul);
            return;
        }
        enemyFish.flagForDespawn();
    }

    protected void damageUBoat(UBoat uBoat) {
        uBoat.takeDamage(this.damage, this.secondsOfInvul);
        flagForDespawn();
    }

    protected void damageRequin(Requin requin) {
        requin.takeDamage(this.damage, 0.1);
        flagForDespawn();
    }

    @Override
    public void manageCollision(GameObject otherObject) {
        if (
                whatFiredIt.getClass().getSuperclass() == otherObject.getClass().getSuperclass() ||
                whatFiredIt.getClass() == otherObject.getClass()
        ) {
            return;
        }
        if (!(otherObject instanceof DamageableObject damageableObject)) { return; }

        dealDamage(damageableObject);
    }

    @Override
    public void checkForDespawn() {
        if (position.getX() > camera.getX() + SCREEN_WIDTH) {
            flagForDespawn();
        }
    }

    public GameObject getWhatFiredIt() {
        return whatFiredIt;
    }
}