package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

import java.util.ArrayList;

public class Fish extends GameObject {
    private double healthpoints = 100;
    private double lifespan = 0;
    private double firedTime = 0;
    private final double COOLDOWN = 0.33;
    private ArrayList<Projectile> projectiles = new ArrayList<>();

    //booleans
    private boolean inCooldown = false;

    public Fish() {this(new Point2D(20, 20), new Point2D(40, 20), Color.RED);}

    public Fish(Point2D position, Point2D taille, Color color) {
        this.position = position;
        this.velocite = new Point2D(0, 0);
        this.VELOCITE_MAX = new Point2D(300, 300);
        this.acceleration = new Point2D(0, 0);
        this.taille = taille;
        this.color = color;
    }

    public void update(double deltaTemps) {
        lifespan += deltaTemps;
        //System.out.println(lifespan+", "+firedTime+", "+inCooldown);

        updatePhysics(deltaTemps);
        for (int i = 0; i < projectiles.size(); i++) {
            projectiles.get(i).update(deltaTemps);
        }

        mouvementHorizontal();
        mouvementVertical();
        tirerBalle();
    }

    private void mouvementVertical() {
        boolean haut = Input.isKeyPressed(KeyCode.W);
        boolean bas = Input.isKeyPressed(KeyCode.S);

        if (haut) {
            velocite = new Point2D(velocite.getX(), -VELOCITE_MAX.getY());
        } else if (bas) {
            velocite = new Point2D(velocite.getX(), +VELOCITE_MAX.getY());
        } else { //Pas de flèche appuyée
            velocite = new Point2D(velocite.getX(), 0);
        }
    }
    private void mouvementHorizontal() {
        boolean gauche = Input.isKeyPressed(KeyCode.A);
        boolean droite = Input.isKeyPressed(KeyCode.D);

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
            projectiles.add(new Projectile(new Point2D(position.getX()+taille.getX(), position.getY())));
            firedTime = lifespan;
            inCooldown = true;
        }

        if (lifespan-firedTime > COOLDOWN) {
            inCooldown = false;
        }
    }

    public void draw(GraphicsContext gc) {
        double x = position.getX();
        double y = position.getY();
        double w = taille.getX();
        double h = taille.getY();
        gc.setFill(color);
        gc.fillPolygon(new double[]{x, x + 2*w/3, x+w, x + 2*w/3, x}, new double[]{y, y+h, y+h/2, y, y+h}, 5);
        /*gc.fillOval(
                position.getX(),
                position.getY(),
                taille.getX(),
                taille.getY()
        );*/
        for (int i = 0; i < projectiles.size(); i++) {
            projectiles.get(i).draw(gc);
        }
    }
}
