package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.GameController;
import com.example.tp2.GameObjects.Enemies.EnemyFish;
import com.example.tp2.GameObjects.GameObject;
import com.example.tp2.UtilitairesDessins;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

public class FishingNet extends Projectile {
    public FishingNet(Point2D spawnPosition, GameController controller, GameObject whatFiredIt) {
        super(spawnPosition, controller, "fishing-net.png", whatFiredIt);
        this.taille = new Point2D(100, 100);
        this.velocite = new Point2D(0, 0);
        this.acceleration = new Point2D(0, 0);
        this.angle = 90;
        controller.addObject(this);
    }

    @Override
    public void updatePhysics(double deltaTemps) {
        position = new Point2D(controller.getJoueur().getPosition().getX()-taille.getX(), controller.getJoueur().getPosition().getY()+controller.getJoueur().getTaille().getY());
        super.updatePhysics(deltaTemps);
    }

    @Override
    protected void damageEnemyFish(EnemyFish enemyFish) {
        //captureFish();
        enemyFish.gettingCaptured(position);
    }

    //public void captureFish() {
    //    if (!isHooking) {
    //        positionInitial = new Point2D(position.getX()-centerOfRotation.getX(), position.getY()-centerOfRotation.getY());
    //        lifespan = 0;
    //        isHooking = true;
    //    }
    //}

    @Override
    public void draw(GraphicsContext context) {
        UtilitairesDessins.drawRotatedImage(context, image, position.getX(), position.getY(), taille.getX(), taille.getY(), angle);
    }
}
