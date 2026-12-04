package com.example.tp2.GameObjects.Enemies;

import com.example.tp2.GameObjects.GameObject;
import com.example.tp2.Hitbox;
import com.example.tp2.MainJavaFX;
import com.example.tp2.ResourcesManager;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.Random;

public class Test extends Enemy {
    private double angleVelocity;
    private double angleAcceleration;
    private double lifespan;

    public Test(double cameraPositionX) {
        var rng = new Random();
        this.healthPoints = 100;
        this.image = ResourcesManager.getImageFromPackage("horrible.png");
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.position = new Point2D(
                cameraPositionX,
                rng.nextDouble(0, MainJavaFX.SCREEN_HEIGHT-taille.getY())
        );
        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), 0);
        this.velocite = new Point2D(0,0);
        this.acceleration = new Point2D(0,0);
        this.angleVelocity = 50;
        this.angleAcceleration = -100;
        this.charge = 0;
    }

    @Override
    protected void updateAngle(double deltaTime) {
        angleVelocity += angleAcceleration*deltaTime;
        angle += angleVelocity*deltaTime;
    }

    @Override
    protected void updateHitbox() {
        double x = position.getX(), y = position.getY();
        hitbox = new Hitbox(new double[]{x+51, x+117, x+150, x+116, x+49, x+16}, new double[]{y+16, y+17, y+75, y+133, y+132, y+75}, angle);
    }

    @Override
    public void manageCollision(GameObject otherObject) {

    }
}
