package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class Projectile extends GameObject {
    protected Image image;

    public Projectile(Point2D position) {
        this(position, new Point2D(20, 20));
    }

    public Projectile(Point2D position, Point2D taille) {
        this.taille = taille;
        this.position = position;
        this.velocite = new Point2D(500, 0);
        this.VELOCITE_MAX = new Point2D(500, -1);
        this.acceleration = new Point2D(0, 0);
        this.color = Color.YELLOW;
    }

    public static Projectile getProjectile(Point2D position, Type.Projectiles projectileType) {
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

    public void draw(GraphicsContext context) {
        context.setFill(color);
        context.fillOval(
                position.getX(),
                position.getY(),
                taille.getX(),
                taille.getY()
        );
    }
}