package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public abstract class GameObject {
    protected Point2D position;
    protected Point2D velocite;
    protected double VELOCITE_MAX = -1;
    protected Point2D acceleration;
    protected GameController controller;
    protected Image image;
    protected Camera camera;

    protected Point2D taille;
    protected Color color;

    protected void updatePhysics(double deltaTemps) {
        this.velocite = velocite.add(acceleration.multiply(deltaTemps));

        var velocityDirection = this.velocite.normalize();
        if (VELOCITE_MAX != 1 && this instanceof Joueur) {
            var clampedVelocity = Math.clamp(velocite.magnitude(), 0, VELOCITE_MAX);
            this.velocite = velocityDirection.multiply(clampedVelocity);
        }

        var newXPos = updateXPos(deltaTemps);
        var newYPos = updateYPos(deltaTemps);

        this.position = new Point2D(newXPos, newYPos);
    }

    protected double updateXPos(double deltaTime) {
        var updatedXVelocity = VELOCITE_MAX != -1 ?
                Math.clamp(
                        velocite.getX(),
                        -VELOCITE_MAX,
                        VELOCITE_MAX
                ) :
                velocite.getX();

        velocite = new Point2D(updatedXVelocity, velocite.getY());

        return position.getX() + updatedXVelocity * deltaTime;
    }

    protected double updateYPos(double deltaTime) {
        var updatedYVelocity = VELOCITE_MAX != -1 ?
                Math.clamp(
                        velocite.getY(),
                        -VELOCITE_MAX,
                        VELOCITE_MAX
                ) :
                velocite.getY();

        velocite = new Point2D(velocite.getX(), updatedYVelocity);

        return position.getY() + updatedYVelocity * deltaTime;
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
