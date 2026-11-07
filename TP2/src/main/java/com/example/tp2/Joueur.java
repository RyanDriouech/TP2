package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

public class Joueur extends GameObject {
    private double healthPoints = 100;
    private double lifespan = 0;
    private double firedTime = 0;
    private final double COOLDOWN = 0.33;
    private final double MAX_HEALTH = 100;
    private GameController controller;

    //booleans
    private boolean inCooldown = false;

    public void setHealthPoints(double newHealthPoints) {
        this.healthPoints = Math.min(newHealthPoints, MAX_HEALTH);
    }

    public Joueur(GameController controller) {
        this(new Point2D(20, 20), new Point2D(102, 90), Color.RED, controller);
    }

    public Joueur(Point2D position, Point2D taille, Color color, GameController controller) {
        this.position = position;
        this.velocite = new Point2D(0, 0);
        this.VELOCITE_MAX = new Point2D(300, 300);
        this.acceleration = new Point2D(0, 0);
        this.taille = taille;
        this.color = color;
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

        if (gauche) {
            velocite = new Point2D(-VELOCITE_MAX.getX(), velocite.getY());
        } else if (droite) {
            velocite = new Point2D(+VELOCITE_MAX.getX(), velocite.getY());
        } else { //Pas de flèche appuyée
            velocite = new Point2D(0, velocite.getY());
        }
    }

    private void tirerBalle() {
        boolean space = Input.isKeyPressed(KeyCode.SPACE);

        if (space && !inCooldown) {
            controller.addObject(new Projectile(
                    new Point2D(
                            position.getX() + taille.getX(),
                            position.getY() + taille.getY() / 2.0
                    )
            ));

            firedTime = lifespan;
            inCooldown = true;
        }

        if (lifespan - firedTime > COOLDOWN) {
            inCooldown = false;
        }
    }

    @Override
    public void draw(GraphicsContext context) {
        StringBuilder imageURL = new StringBuilder();
        imageURL.append("/gontrand/");

        if (Input.isKeyPressed(KeyCode.A))
            imageURL.append("gontrand-arriere");
        else if (Input.isKeyPressed(KeyCode.D))
            imageURL.append("gontrand-avant");
        else
            imageURL.append("gontrand");

        imageURL.append(".png");
        context.drawImage(new Image(imageURL.toString()), position.getX(), position.getY());
    }
}
