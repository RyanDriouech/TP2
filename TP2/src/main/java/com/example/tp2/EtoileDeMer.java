package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class EtoileDeMer extends Projectile {
    Image image = new Image(getClass().getResourceAsStream("/projectiles/etoile.png"));

    public EtoileDeMer(Point2D position) {
        super(position);
    }

    public EtoileDeMer(Point2D position, Point2D taille, Color color) {
        super(position, taille, color);
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.drawImage(image, position.getX(), position.getY());
    }
}
