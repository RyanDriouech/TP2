package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

import static com.example.tp2.MainJavaFX.HEIGHT;
import static com.example.tp2.MainJavaFX.WIDTH;

public class Joueur extends GameObject {
    private double healthpoints = 100;
    private double lifespan = 0;
    private double firedTime = 0;
    private final double COOLDOWN = 0.33;
    private GameController controller;

    //booleans
    private boolean inCooldown = false;
    private boolean isMoving = false;
    private boolean isFacingRight = true;

    public void setHealthpoints(double healthpoints) {
        this.healthpoints = healthpoints;
    }

    public Joueur(GameController controller) {
        this.taille = new Point2D(102, 90);
        this.position = new Point2D(0, (HEIGHT-taille.getY())/2);
        this.velocite = new Point2D(0, 0);
        this.VELOCITE_MAX = new Point2D(300, 300);
        this.acceleration = new Point2D(0, 0);
        this.color = Color.RED;
        this.controller = controller;
    }

    @Override
    public void update(double deltaTemps) {
        lifespan += deltaTemps;
        //System.out.println(lifespan+", "+firedTime+", "+inCooldown);

        super.update(deltaTemps);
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

        if (gauche) {
            velocite = new Point2D(-VELOCITE_MAX.getX(), velocite.getY());
            isFacingRight = false;
            isMoving = true;
        } else if (droite) {
            velocite = new Point2D(+VELOCITE_MAX.getX(), velocite.getY());
            isFacingRight = true;
            isMoving = true;
        } else { //Pas de flèche appuyée
            velocite = new Point2D(0, velocite.getY());
            isMoving = false;
        }
    }

    private void tirerBalle() {
        boolean space = Input.isKeyPressed(KeyCode.SPACE);

        if (space && !inCooldown) {
            controller.addObject(Projectile.getProjectile(new Point2D(position.getX()+taille.getX(), position.getY()), controller.currentProjectileType));
            firedTime = lifespan;
            inCooldown = true;
        }

        if (lifespan-firedTime > COOLDOWN) {
            inCooldown = false;
        }
    }

    @Override
    public void draw(GraphicsContext gc) {
        if (isMoving) {
            if (isFacingRight) {
                gc.drawImage(new Image(getClass().getResourceAsStream("/gontrand/gontrand-avant.png")), position.getX(), position.getY());
            } else {
                gc.drawImage(new Image(getClass().getResourceAsStream("/gontrand/gontrand-arriere.png")), position.getX(), position.getY());
            }
        } else {
            gc.drawImage(new Image(getClass().getResourceAsStream("/gontrand/gontrand.png")), position.getX(), position.getY());
        }
        if (controller.debugging) {
            gc.setFill(Color.YELLOW);
            gc.strokeRect(position.getX(), position.getY(), taille.getX(), taille.getY());
        }
    }
}
