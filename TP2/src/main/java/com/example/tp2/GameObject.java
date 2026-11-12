package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public abstract class GameObject {
    protected Point2D position;
    protected Point2D velocite;
    protected Point2D VELOCITE_MAX = new Point2D(-1, -1);
    protected Point2D acceleration;
    protected GameController controller;
    protected Image image;
    protected Camera camera;

    protected Point2D taille;
    protected Color color;

    protected void updatePhysics(double deltaTemps) {
        velocite = velocite.add(acceleration.multiply(deltaTemps));

        velocite = new Point2D(
                VELOCITE_MAX.getX() != -1 ?
                        Math.clamp(
                                velocite.getX(),
                                -VELOCITE_MAX.getX(),
                                VELOCITE_MAX.getX()
                        ) :
                        velocite.getX(),

                VELOCITE_MAX.getY() != -1 ?
                        Math.clamp(
                                velocite.getY(),
                                -VELOCITE_MAX.getY(),
                                VELOCITE_MAX.getY()
                        ) :
                        velocite.getY());

        position = position.add(velocite.multiply(deltaTemps));
    }

    protected boolean checkCollisions(GameObject otherObject) {
        return (
                this.position.getX() + this.taille.getX() >= otherObject.position.getX() &&
                this.position.getX() <= otherObject.position.getX() + otherObject.taille.getX() &&
                this.position.getY() + this.taille.getY() >= otherObject.position.getY() &&
                this.position.getY() <= otherObject.position.getY() + otherObject.taille.getY()
        );
    }

    protected void draw(GraphicsContext context) {
        context.drawImage(image, position.getX(), position.getY());
    }

    protected void debugDraw(GraphicsContext context) {
        this.draw(context);
        context.setStroke(Color.YELLOW);
        context.setLineWidth(2);
        context.strokeRect(position.getX(), position.getY(), taille.getX(), taille.getY());
    }
}
