package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Projectile extends GameObject{
    public Projectile(Point2D position) {this(position, new Point2D(20, 20), Color.YELLOW);}

    public Projectile(Point2D position, Point2D taille, Color color) {
        this.position = position;
        this.velocite = new Point2D(300, 0);
        this.VELOCITE_MAX = new Point2D(300, 300);
        this.acceleration = new Point2D(0, 0);
        this.taille = taille;
        this.color = color;
    }

    public static Projectile getProjectile(Point2D position, GameController.projectileType projectileType) {
        switch (projectileType) {
            case EtoileDeMer -> {
                return new EtoileDeMer(position);
            }
            case TrioHippocampes -> {
                return new TrioHippocampes(position);
            }
            case BoiteSardines -> {
                return new BoiteSardines(position);
            }
            default -> {
                return new Projectile(position);
            }
        }
    }

    public void draw(GraphicsContext gc) {
        gc.setFill(color);
        gc.fillOval(
                position.getX(),
                position.getY(),
                taille.getX(),
                taille.getY()
        );
    }
}