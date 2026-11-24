package com.example.tp2.GameObjects;

import com.example.tp2.ResourcesManager;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;

public class Projectile extends GameObject {
    public Projectile(Point2D spawnPosition, String URL) {
        this.image = ResourcesManager.getImageFromPackage("/projectiles/" + URL);
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.worldPosition = new Point2D(spawnPosition.getX() - taille.getY() / 2, spawnPosition.getY() - taille.getY() / 2);
        this.velocite = new Point2D(500, 0);
        this.VELOCITE_MAX = -1;
        this.acceleration = new Point2D(0, 0);
        this.color = Color.YELLOW;
    }
}