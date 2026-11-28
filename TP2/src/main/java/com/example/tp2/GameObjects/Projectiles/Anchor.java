package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.Despawnable;
import com.example.tp2.GameController;
import com.example.tp2.GameObjects.Enemy;
import com.example.tp2.GameObjects.GameObject;
import com.example.tp2.GameObjects.Requin;
import com.example.tp2.GameObjects.UBoat;
import com.example.tp2.UtilitairesDessins;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import static com.example.tp2.MainJavaFX.SCREEN_HEIGHT;

public class Anchor extends Projectile {
    private final double DAMAGE = 5;
    private final double SECONDS_OF_INVUL = 0.5;

    private Point2D centerPositionJoueur;

    private boolean hasTouched = false;

    public Anchor(Point2D spawnPosition, GameController controller, GameObject whatFiredIt) {
        super(spawnPosition, controller, "anchor.png", whatFiredIt);
        this.taille = new Point2D(175, 175);
        this.position = new Point2D(spawnPosition.getX() - taille.getY() / 2, spawnPosition.getY() - taille.getY() / 2);
        this.centerPositionJoueur = spawnPosition;
        this.velocite = new Point2D(0, 400);
        this.acceleration = new Point2D(0, 400);
    }

    @Override
    protected void updateVelocity(double deltaTemps) {
        controller.getJoueur().setAnchored(true);
        controller.getJoueur().setPosition(
            new Point2D(
                    getCenterPosition().getX() - controller.getJoueur().getTaille().getX() / 2,
                    getCenterPosition().getY() - controller.getJoueur().getTaille().getY() / 2
            )
        );
        //System.out.println(controller.getJoueur().getPosition()+" "+getCenterPosition());
        super.updateVelocity(deltaTemps);
    }

    @Override
    public void draw(GraphicsContext context) {
        UtilitairesDessins.drawRotatedImage(context, image, position.getX(), position.getY(), 150, 150, angle);
    }

    @Override
    public void manageCollision(GameObject otherObject) {
        super.manageCollision(otherObject);
        if (otherObject instanceof Enemy) {hasTouched = true;}
    }

    @Override
    public void damageUBoat(UBoat uBoat) {
        super.damageUBoat(uBoat);
        controller.getJoueur().setAnchored(false);
    }

    @Override
    public void damageRequin(Requin requin) {
        super.damageRequin(requin);
        controller.getJoueur().setAnchored(false);
    }

    @Override
    public void checkForDespawn() {
        if (getCenterPosition().getY() <= camera.getY() + SCREEN_HEIGHT) {
            return;
        }

        controller.deleteObject(this);
        controller.getJoueur().setAnchored(false);

        if (!hasTouched) {
            controller.getJoueur().takeDamage(DAMAGE, SECONDS_OF_INVUL);
        }
    }
}
