package com.example.tp2.GameObjects;

import com.example.tp2.MainJavaFX;
import com.example.tp2.ResourcesManager;
import javafx.geometry.Point2D;

public class Decor extends GameObject {
    public Decor(double xPosition) {
        this.image = ResourcesManager.getDecor(-1, -1);
        this.velocite = new Point2D(0,0);
        this.acceleration = new Point2D(0,0);
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.worldPosition = new Point2D(xPosition, MainJavaFX.LEVEL_HEIGHT - this.taille.getY() + 10);
    }

    public double getXPosition() {
        return this.worldPosition.getX();
    }
}
