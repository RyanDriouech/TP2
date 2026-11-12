package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class Projectile extends GameObject {
    protected Image image;

    public Projectile(Point2D spawnPosition, String URL) {
        this.image = ResourcesManager.getImageFromPackage("/projectiles/" + URL);
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.position = new Point2D(spawnPosition.getX(), spawnPosition.getY() - taille.getY() / 2);
        this.velocite = new Point2D(500, 0);
        this.VELOCITE_MAX = new Point2D(500, -1);
        this.acceleration = new Point2D(0, 0);
        this.color = Color.YELLOW;
    }

    public void draw(GraphicsContext context) {
        context.drawImage(image, position.getX(), position.getY());
    }
}