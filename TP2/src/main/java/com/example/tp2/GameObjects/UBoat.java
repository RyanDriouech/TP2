package com.example.tp2.GameObjects;

import com.example.tp2.Hitbox;
import com.example.tp2.MainJavaFX;
import com.example.tp2.types.Projectiles;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.Random;

public class UBoat extends Enemy {
    private int currentPhase = 1;
    private double currentTime = 0;
    private double timeSinceLastFired = 0;
    private Point2D destination;
    private double speed = 10;
    private double phase1DefXPos;
    private Random rng = new Random();

    private final double PERIOD = 20;

    private boolean attacking = true;
    private boolean returning = false;

    //Spawn positions: Measured relative to the U-Boat sprite.
    private final Point2D UPPER_TORP_TUBE_POS = new Point2D(72, 213);
    private final Point2D LOWER_TORP_TUBE_POS = new Point2D(84, 241);
    private final Point2D BOW_GUN_POS = new Point2D(655,130);
    private final Point2D STERN_GUN_POS = new Point2D(1239,130);
    private final Point2D MG_POS = new Point2D(1024,77);

    public UBoat(double cameraPositionX) {
        this.maxHealth = 50;
        regenerateMaxHealth();
        this.image = new Image("uboat.png");
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.position = new Point2D(
                MainJavaFX.SCREEN_WIDTH * 2/3 + cameraPositionX,
                MainJavaFX.SCREEN_HEIGHT / 2
        );
        this.phase1DefXPos = position.getX();
        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), 0);
        this.velocite = new Point2D(0,0);
        this.acceleration = new Point2D(0,0);
        this.charge = this.charge * 10;
    }

    @Override
    public void updatePhysics(double deltaTemps) {
        currentTime += deltaTemps;
        manageBattle();
        super.updatePhysics(deltaTemps);
        if (destination != null) {
            checkDestination();
        }
    }

    public void setDestination(Point2D destination) {
        this.destination = destination;
    }

    private void checkDestination() {
        var marginOfError = 1;
        System.out.println(Math.abs(destination.subtract(position).magnitude()) < marginOfError);
        if (Math.abs(destination.subtract(position).magnitude()) < marginOfError) {
            System.out.println(velocite.magnitude());
            System.out.println(destination);
            destination = null;
            if (!returning) {
                returning = true;
            }
        }
    }

    @Override
    protected void updateVelocity(double deltaTemps) {
        if (destination == null) {
            velocite = new Point2D(0,0);
        } else {
            if (returning) {
                destination = new Point2D(phase1DefXPos, calculateSine());
            }
            velocite = destination.subtract(position);
        }
    }

    @Override
    protected double updateYPos(double deltaTime) {
        if (destination != null) {
            return super.updateYPos(deltaTime);
        }

        return calculateSine();
    }

    private double calculateSine() {
        var padding = 10;
        var torpHeight = 24;
        var upperSineLimit = padding - UPPER_TORP_TUBE_POS.getY();
        var lowerSineLimit = MainJavaFX.getLevelHeight() - LOWER_TORP_TUBE_POS.getY() - padding - torpHeight;
        var sineWaveCenter = (upperSineLimit + lowerSineLimit) / 2;
        var currentSine = Math.sin(2 * Math.PI * currentTime / PERIOD);
        var sineLimit = lowerSineLimit - sineWaveCenter;

        return sineLimit * currentSine + sineWaveCenter;
    }

    public void manageBattle() {
        var cooldown = 3;

        if (currentTime >= timeSinceLastFired + cooldown) {
            //switch (rng.nextInt(4)) {
            //    case 0 -> fireMagneticTorpedo();
            //    case 1 -> fireFragTorpedo();
            //    case 2 -> fireNavalMine();
            //    case 3 -> fireGuns();
            //}
            //timeSinceLastFired = currentTime;
            setDestination(new Point2D(0,0));
            timeSinceLastFired = currentTime;
        }
    }


    public void fireMagneticTorpedo() {
        Point2D spawnPoint = rng.nextInt(2) == 0 ? UPPER_TORP_TUBE_POS : LOWER_TORP_TUBE_POS;
        spawnPoint = spawnPoint.add(position);
        controller.spawnProjectile(spawnPoint, Projectiles.MagneticTorpedo, this);
    }

    public void fireFragTorpedo() {
        Point2D spawnPoint = rng.nextInt(2) == 0 ? UPPER_TORP_TUBE_POS : LOWER_TORP_TUBE_POS;
        spawnPoint = spawnPoint.add(position);
        controller.spawnProjectile(spawnPoint, Projectiles.FragTorpedo, this);
    }

    public void fireNavalMine() {
        System.out.println("Fired Naval Mine");
    }

    public void fireGuns() {
        System.out.println("Fired Guns");
    }

    @Override
    public void takeDamage(double damage, double addedSecondsOfInvul) {
        System.out.println(healthPoints);
        super.takeDamage(damage, addedSecondsOfInvul);
        if (this.healthPoints == 25) {
            nextPhase();
        }
        if (this.healthPoints == 0) {
            controller.deleteObject(this);
            controller.disableCameraLock();
        }
    }

    private void nextPhase() {
        currentPhase++;
        switch (currentPhase) {
            case 1 -> {}
            case 2 -> {}
        }
    }

    @Override
    public void manageCollision(GameObject otherObject) {

    }
}