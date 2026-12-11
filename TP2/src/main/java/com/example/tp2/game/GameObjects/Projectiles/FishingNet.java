package com.example.tp2.game.GameObjects.Projectiles;

import com.example.tp2.game.GameController;
import com.example.tp2.game.GameObjects.Enemies.EnemyFish;
import com.example.tp2.game.GameObjects.GameObject;
import com.example.tp2.game.UtilitairesDessins;
import com.example.tp2.game.types.Projectiles;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

import java.util.ArrayList;

public class FishingNet extends Projectile {
    private double lifespan = 0;
    private double velociteAngle = 0;

    private boolean isThrowing = false;
    private ArrayList<EnemyFish> capturedFish = new ArrayList<>();

    public FishingNet(Point2D spawnPosition, GameController controller, GameObject whatFiredIt) {
        super(spawnPosition, controller, "fishing-net.png", whatFiredIt);
        this.taille = new Point2D(100, 100);
        this.velocite = new Point2D(0, 0);
        this.acceleration = new Point2D(0, 0);
        this.angle = 90;
    }

    @Override
    public void updatePhysics(double deltaTemps) {
        if (!isThrowing) {
            position = new Point2D(controller.getJoueur().getPosition().getX() - taille.getX(), controller.getJoueur().getPosition().getY() + controller.getJoueur().getTaille().getY());
        }
        if (isThrowing) {
            lifespan += deltaTemps;
        }
        super.updatePhysics(deltaTemps);
    }

    @Override
    protected void updateAngle(double deltaTime) {
        angle += velociteAngle * deltaTime;
        if (Math.abs(angle) > 360) {
            velociteAngle = 0;
            angle = 0;
        }
    }

    @Override
    protected void damageEnemyFish(EnemyFish enemyFish) {
        if (!capturedFish.contains(enemyFish)) {
            capturedFish.add(enemyFish);
        } else {
            enemyFish.gettingCaptured(this);
        }
    }

    public void throwFish() {
        if (!isThrowing) {
            this.velocite = new Point2D(400, 200*Math.signum(controller.getJoueur().getVelocite().getY()));
            velociteAngle = 120;
            for (EnemyFish fish : capturedFish) {
                fish.gettingThrown();
            }
        }
        isThrowing = true;
    }

    @Override
    public void draw(GraphicsContext context) {
        UtilitairesDessins.drawRotatedImage(context, image, position.getX(), position.getY(), taille.getX(), taille.getY(), angle);
    }

    @Override
    public void checkForDespawn() {
        if (lifespan > 3) {
            flagForDespawn();
            controller.updateProjectileType(Projectiles.FishingNet);
        }
    }
}
