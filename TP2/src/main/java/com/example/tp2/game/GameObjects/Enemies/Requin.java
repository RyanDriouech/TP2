package com.example.tp2.game.GameObjects.Enemies;

import com.example.tp2.game.*;
import com.example.tp2.game.GameObjects.GameObject;
import com.example.tp2.game.GameObjects.Joueur;
import com.example.tp2.game.types.Achievements;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Random;

import static com.example.tp2.game.MainJavaFX.SCREEN_HEIGHT;
import static com.example.tp2.game.MainJavaFX.SCREEN_WIDTH;

public class Requin extends Enemy implements Despawnable {
    public static int LEVEL_APPEARANCE = 5;
    private final static double PREP_TIME = 3;
    private final static double LOCKING_TIME = 0.75;
    private final static double CHARGING_VELOCITY = 2000;
    private final static double DAMAGE = 15;
    private final static double CHARGING_DAMAGE = 45;
    private final double SECONDS_OF_INVUL = 2;


    private Point2D eyePosition;
    private Image eyeImage;
    private double preparationStartingTime;
    private Point2D lockedPosition;

    private boolean preparing = false;
    private boolean locking = false;
    private boolean charging = false;

    public Requin(GameController controller) {
        this.controller = controller;
        this.camera = controller.getCamera();

        var rng = new Random();
        this.maxHealth = 100;
        this.healthPoints = maxHealth;
        this.image = ResourcesManager.getImageFromPackage("/enemies/shark.png");
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.position = new Point2D(
                camera.getX()-taille.getX()-100,
                rng.nextDouble(0, MainJavaFX.SCREEN_HEIGHT-taille.getY())
        );
        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), 0);
        this.velocite = new Point2D(0,0);
        this.acceleration = new Point2D(0,0);
        this.charge = 0;
        this.eyeImage = ResourcesManager.getImageFromPackage("/enemies/eyeShark.png");
        this.eyePosition = new Point2D(163, 8);
    }

    @Override
    public void updatePhysics(double deltaTime) {
        if (!preparing && getCenterPosition().getX() + eyePosition.getX() < camera.getX()) {
            velocite = new Point2D(100+controller.getJoueur().getVelocite().getX(), 0);
            preparationStartingTime = lifespan;
            lockedPosition = new Point2D(position.getX()-camera.getX(), position.getY());
        } else {
            velocite = new Point2D(0, 0);
            preparing = true;
        }
        if (!charging) {
            position = new Point2D(lockedPosition.getX()+camera.getX(), position.getY());
        }
        if (charging) {
            velocite = new Point2D(CHARGING_VELOCITY*Math.cos(Math.toRadians(angle)), -CHARGING_VELOCITY*Math.sin(Math.toRadians(angle)));
        } else if (lifespan - preparationStartingTime > PREP_TIME) {
            charging = true;
        } else if (lifespan - preparationStartingTime > PREP_TIME-LOCKING_TIME) {
            locking = true;
        }
        super.updatePhysics(deltaTime);
    }

    @Override
    protected void updateAngle(double deltaTime) {
        if (!locking) {
            angle = -Math.toDegrees(Math.atan2(controller.getJoueur().getCenterPosition().getY()-getCenterPosition().getY(), controller.getJoueur().getCenterPosition().getX()-getCenterPosition().getX()));
        }
    }

    @Override
    public void takeDamage(double damage, double addedSecondsOfInvul) {
        super.takeDamage(damage, addedSecondsOfInvul);
        if (this.healthPoints == 0) {
            flagForDespawn();
            controller.getAchievement(Achievements.SHARK_HUNTER);
        }
        if (preparing) {
            preparationStartingTime = lifespan;
        }
    }

    @Override
    public void manageCollision(GameObject otherObject) {
        if (otherObject instanceof Joueur) {
            if (charging) {
                controller.getJoueur().takeDamage(CHARGING_DAMAGE, SECONDS_OF_INVUL);
            } else {
                controller.getJoueur().takeDamage(DAMAGE, SECONDS_OF_INVUL);
            }
        }
    }

    @Override
    public void draw(GraphicsContext context) {
        UtilitairesDessins.drawRotatedImage(context, image, position.getX(), position.getY(), angle);

        if (locking) {
            drawEye(context);
        }
    }

    private void drawEye(GraphicsContext context) {
        context.save();
        context.rotate(-angle);
        double cx = getCenterPosition().getX();
        double cy = getCenterPosition().getY();
        context.drawImage(
                eyeImage,
                UtilitairesDessins.rotateShape(cx, -cy, angle).getX()+eyePosition.getX(),
                -UtilitairesDessins.rotateShape(cx, -cy, angle).getY()+eyePosition.getY()
        );
        context.restore();
    }

    @Override
    public void checkForDespawn() {
        if (
                position.getX() > camera.getX() + SCREEN_WIDTH ||
                position.getY() > camera.getY() + SCREEN_HEIGHT ||
                getEndPosition().getY() < camera.getY()
        ) {
            flagForDespawn();
        }
    }
}
