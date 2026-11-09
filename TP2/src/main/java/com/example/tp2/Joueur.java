package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

import static com.example.tp2.MainJavaFX.HEIGHT;

public class Joueur extends GameObject {
    private final double COOLDOWN = 0.5;
    private final double MAX_HEALTH = 100;

    private double healthPoints = 100;
    private double lifespan = 0;
    private double firedTime = 0;
    private GameController controller;

    //booleans
    private boolean inCooldown = false, isMoving = false, isMovingRight = false;

    public void setHealthPoints(double newHealthPoints) {
        this.healthPoints = Math.min(newHealthPoints, MAX_HEALTH);
    }

    public Joueur(GameController controller) {
        this.taille = new Point2D(102, 90);
        this.position = new Point2D(0, (HEIGHT - taille.getY()) / 2);
        this.velocite = new Point2D(0, 0);
        this.VELOCITE_MAX = new Point2D(300, 300);
        this.acceleration = new Point2D(0, 0);
        this.color = Color.RED;
        this.controller = controller;
    }

    @Override
    public void update(double deltaTemps, GraphicsContext graphicsContext) {
        lifespan += deltaTemps;
        //System.out.println(lifespan+", "+firedTime+", "+inCooldown);

        super.update(deltaTemps, graphicsContext);
        mouvement();
        tirerBalle();
    }

    private void mouvement() {
        boolean haut = Input.isKeyPressed(KeyCode.W);
        boolean bas = Input.isKeyPressed(KeyCode.S);
        boolean gauche = Input.isKeyPressed(KeyCode.A);
        boolean droite = Input.isKeyPressed(KeyCode.D);

        if (haut) {
            velocite = new Point2D(velocite.getX(), -VELOCITE_MAX.getY());
        } else if (bas) {
            velocite = new Point2D(velocite.getX(), +VELOCITE_MAX.getY());
        } else { //Pas de flèche appuyée
            velocite = new Point2D(velocite.getX(), 0);
        }

        isMoving = true;
        isMovingRight = false;

        if (gauche) {
            velocite = new Point2D(-VELOCITE_MAX.getX(), velocite.getY());
        } else if (droite) {
            isMovingRight = true;
            velocite = new Point2D(+VELOCITE_MAX.getX(), velocite.getY());
        } else { //Pas de flèche appuyée
            isMoving = false;
            velocite = new Point2D(0, velocite.getY());
        }
    }

    private void tirerBalle() {
        boolean space = Input.isKeyPressed(KeyCode.SPACE);

        if (space && !inCooldown) {
            controller.addObject(Projectile.getProjectile
                    (new Point2D(
                                    position.getX() + taille.getX(),
                                    position.getY() + taille.getY() / 2.0
                            ),
                            controller.currentProjectileType)
            );
            firedTime = lifespan;
            inCooldown = true;
        }

        if (lifespan - firedTime > COOLDOWN) {
            inCooldown = false;
        }
    }

    @Override
    public void draw(GraphicsContext context) {
        String URL;

        if (isMoving && isMovingRight) {
            URL = "/gontrand/gontrand-avant.png";
        } else if (isMoving) {
            URL = "/gontrand/gontrand-arriere.png";
        } else {
            URL = "/gontrand/gontrand.png";
        }

        context.drawImage(ResourcesManager.getImageFromPackage((URL)), position.getX(), position.getY());

        if (controller.debugging) {
            context.setFill(Color.YELLOW);
            context.strokeRect(position.getX(), position.getY(), taille.getX(), taille.getY());
        }
    }
}
