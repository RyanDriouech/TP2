package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class EtoileDeMer extends Projectile {
    private Image image = ResourcesManager.getImageFromPackage(("/projectiles/etoile.png"));

    public EtoileDeMer(Point2D position) {
        super(position);
        taille = new Point2D(image.getWidth(), image.getWidth());
        this.position = new Point2D(position.getX(), position.getY() - taille.getY() / 2);
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.drawImage(image, position.getX(), position.getY());
    }
}
