package com.example.tp2.GameObjects;

import com.example.tp2.MainJavaFX;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.Random;

public class UBoat extends Enemy {
    private int currentPhase = 1;

    public UBoat(double cameraPositionX) {
        this.healthPoints = 50;
        var defImage = new Image("uboat.png");
        this.image = new Image("uboat.png", defImage.getWidth() * 4, defImage.getHeight() * 4, false, false);
        var rng = new Random();
        this.position = new Point2D(
                MainJavaFX.SCREEN_WIDTH - 10 + cameraPositionX,
                rng.nextDouble(MainJavaFX.SCREEN_HEIGHT / 5, MainJavaFX.SCREEN_HEIGHT * 4 / 5)
        );
        this.velocite = new Point2D(0,0);
        this.acceleration = new Point2D(0,0);
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.charge = this.charge * 2;
    }

    public void fireMagneticTorpedo() {

    }

    public void fireFragTorpedo() {

    }

    public void fireNavalMine() {

    }

    public void fireGuns() {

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
}