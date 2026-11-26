package com.example.tp2.GameObjects;

import com.example.tp2.*;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import jdk.jshell.execution.Util;

import java.util.Random;

public class Requin extends Enemy {
    private Point2D eyePosition;
    private double lifespan;

    public Requin(double cameraPositionX) {
        var rng = new Random();
        this.healthPoints = 100;
        this.image = new Image("shark.png");
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.position = new Point2D(
                cameraPositionX/*-taille.getX()*/,
                rng.nextDouble(0, MainJavaFX.SCREEN_HEIGHT-taille.getY())
        );
        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), 0);
        this.velocite = new Point2D(0,0);
        this.acceleration = new Point2D(0,0);
        this.charge = 0;
    }

    @Override
    protected double updateAngle(double deltaTime) {
        lifespan += deltaTime;
        hitbox.refreshPoints(position.getX(), position.getY(), taille.getX(), taille.getY(), angle);
        return super.updateAngle(deltaTime);
    }

    @Override
    public void takeDamage(double damage, double addedSecondsOfInvul) {
        super.takeDamage(damage, addedSecondsOfInvul);
        if (this.healthPoints == 0) {
            controller.deleteObject(this);
        }
    }

    @Override
    public void manageCollision(GameObject otherObject) {

    }

    @Override
    public void draw(GraphicsContext context) {
        double angle = -Math.toDegrees(Math.atan2(controller.getJoueur().getCenterPosition().getY()-getCenterPosition().getY(), controller.getJoueur().getCenterPosition().getX()-getCenterPosition().getX()));
        //System.out.println(angle);
        UtilitairesDessins.drawRotatedImage(context, image, position.getX(), position.getY(), angle);
    }
}
