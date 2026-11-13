package com.example.tp2.GameObjects;

import com.example.tp2.*;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

import static com.example.tp2.MainJavaFX.SCREEN_HEIGHT;

public class Joueur extends GameObject {
    private final double COOLDOWN = 0.5;
    private final double MAX_HEALTH = 100;
    private final double ACCELERATION_RATE = 1000;
    private final double SECONDS_OF_INVUL = 2;

    private double healthPoints = 100;
    private double lifespan = 0;
    private double firedTime = 0;
    private double timeSinceLastHit = 0;

    private Camera camera;

    //booleans
    private boolean inCooldown = false, isMoving = false, isFacingRight = true, invincible = false;

    public void setHealthPoints(double healthPoints) {
        this.healthPoints = healthPoints;
    }

    public double getPercentageHealth() {
        return healthPoints / MAX_HEALTH;
    }

    public void takeDamage(double damage) {
        if (!invincible) {
            timeSinceLastHit = lifespan;
            this.healthPoints = Math.max(0, healthPoints - damage);
            invincible = true;
        }

        if (healthPoints <= 0) {
            controller.sendGameOver();
        }
    }

    public void reset() {
        position = new Point2D(0, SCREEN_HEIGHT / 2 - this.taille.getY() / 2);
        velocite = new Point2D(VELOCITE_MAX, 0);
    }

    public Joueur(GameController controller) {
        this.taille = new Point2D(102, 90);
        this.position = new Point2D(0, SCREEN_HEIGHT / 2 - this.taille.getY() / 2);
        this.VELOCITE_MAX = 300;
        this.velocite = new Point2D(VELOCITE_MAX, 0);
        this.acceleration = new Point2D(0, 0);
        this.color = Color.RED;
        this.controller = controller;
        this.camera = controller.getCamera();
    }

    @Override
    public void updatePhysics(double deltaTemps) {
        lifespan += deltaTemps;
        //System.out.println(lifespan+", "+firedTime+", "+inCooldown);

        mouvement();
        super.updatePhysics(deltaTemps);
        adjustPosition();
        tirerBalle();
        if (lifespan - timeSinceLastHit > SECONDS_OF_INVUL) {
            invincible = false;
        }
    }

    private void mouvement() {
        boolean haut = Input.isKeyPressed(KeyCode.W);
        boolean bas = Input.isKeyPressed(KeyCode.S);
        boolean gauche = Input.isKeyPressed(KeyCode.A);
        boolean droite = Input.isKeyPressed(KeyCode.D);

        double newAccelerationX, newAccelerationY;

        if (haut) {
            newAccelerationY = -ACCELERATION_RATE;
        } else if (bas) {
            newAccelerationY = ACCELERATION_RATE;
        } else { //Pas de flèche appuyée
            newAccelerationY = -ACCELERATION_RATE * Math.signum(velocite.getY()) * velocite.magnitude() / VELOCITE_MAX;
        }

        isMoving = true;

        if (gauche) {
            isFacingRight = false;
            newAccelerationX = -ACCELERATION_RATE;
        } else if (droite) {
            isFacingRight = true;
            newAccelerationX = ACCELERATION_RATE;
        } else { //Pas de flèche appuyée
            isMoving = false;
            newAccelerationX = -ACCELERATION_RATE * Math.signum(velocite.getX()) * velocite.magnitude() / VELOCITE_MAX;
        }

        acceleration = new Point2D(newAccelerationX, newAccelerationY);
    }

    private void adjustPosition() {
        if (position.getX() > camera.getX() + MainJavaFX.SCREEN_WIDTH - taille.getX()) {
            controller.nextLevel();
        }

        position = new Point2D(
                Math.clamp(
                        position.getX(),
                        camera.getX(),
                        camera.getX() + MainJavaFX.SCREEN_WIDTH - taille.getX()
                ),
                Math.clamp(
                        position.getY(),
                        camera.getY(),
                        camera.getY() + SCREEN_HEIGHT - taille.getY()
                )
        );
        double dx = position.getX() - camera.getX() - GameController.LIMIT_LINE_X < 0 ?
                0 :
                position.getX() - camera.getX() - GameController.LIMIT_LINE_X;

        camera.adjustPositionX(dx);
        //System.out.println(dx);
        //position = new Point2D(
        //        Math.clamp(this.position.getX(), 0, xLimit),
        //        Math.clamp(this.position.getY(), 0, SCREEN_HEIGHT - this.taille.getY())
        //);
    }

    private void tirerBalle() {
        boolean space = Input.isKeyPressed(KeyCode.SPACE);

        if (lifespan - firedTime > COOLDOWN) {
            inCooldown = false;
        }

        if (!space || inCooldown) return;

        var projectileSpawn = new Point2D(
                position.getX() + taille.getX(),
                position.getY() + taille.getY() / 2.0
        );

        Projectile projectile;
        switch (controller.getCurrentProjectileType()) {
            case EtoileDeMer -> projectile = new EtoileDeMer(projectileSpawn);
            case TrioHippocampes -> projectile = new TrioHippocampes(projectileSpawn, controller);
            case BoiteSardines -> projectile = new BoiteSardines(projectileSpawn, controller);
            default -> projectile = new Projectile(projectileSpawn, "null");
        }

        controller.addObject(projectile);

        firedTime = lifespan;
        inCooldown = true;
    }

    @Override
    public void draw(GraphicsContext context) {
        String URL;

        if (!invincible) {
            if (isMoving && isFacingRight) {
                URL = "/gontrand/gontrand-avant.png";
            } else if (isMoving) {
                URL = "/gontrand/gontrand-arriere.png";
            } else if (isFacingRight) {
                URL = "/gontrand/gontrand.png";
            } else {
                URL = "/gontrand/gontrand-flotter-arriere.png";
            }
        } else {
            if (isFacingRight) {
                URL = "/gontrand/gontrand-outch.png";
            } else {
                URL = "/gontrand/gontrand-outch-arriere.png";
            }
        }

        this.image = ResourcesManager.getImageFromPackage(URL);
        super.draw(context);
    }
}
