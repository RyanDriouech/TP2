package com.example.tp2.GameObjects;

import com.example.tp2.Camera;
import com.example.tp2.GameController;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public abstract class GameObject {
    protected Point2D worldPosition;
    protected Point2D velocite;
    protected double VELOCITE_MAX = -1;
    protected Point2D acceleration;
    protected GameController controller;
    protected Image image;
    protected Camera camera;

    protected Point2D taille;
    protected Color color;

    public Point2D getWorldPosition() {
        return worldPosition;
    }

    public void setWorldPosition(Point2D pos) {
        worldPosition = pos;
    }

    public Point2D getTaille() {
        return taille;
    }

    public void updatePhysics(double deltaTemps) {
        this.velocite = velocite.add(acceleration.multiply(deltaTemps));

        updateVelocity();
        var newXPos = updateXPos(deltaTemps);
        var newYPos = updateYPos(deltaTemps);

        this.worldPosition = new Point2D(newXPos, newYPos);
    }

    protected void updateVelocity() {
        if (VELOCITE_MAX != -1) {
            var velocityDirection = this.velocite.normalize();
            var clampedVelocity = Math.clamp(velocite.magnitude(), 0, VELOCITE_MAX);
            this.velocite = velocityDirection.multiply(clampedVelocity);
        }
    }

    protected double updateXPos(double deltaTime) {
        return worldPosition.getX() + velocite.getX() * deltaTime;
    }

    protected double updateYPos(double deltaTime) {
        return worldPosition.getY() + velocite.getY() * deltaTime;
    }

    public boolean checkCollisions(GameObject otherObject) {
        return (
                this.worldPosition.getX() + this.taille.getX() >= otherObject.worldPosition.getX() &&
                this.worldPosition.getX() <= otherObject.worldPosition.getX() + otherObject.taille.getX() &&
                this.worldPosition.getY() + this.taille.getY() >= otherObject.worldPosition.getY() &&
                this.worldPosition.getY() <= otherObject.worldPosition.getY() + otherObject.taille.getY()
        );
    }

    public void draw(GraphicsContext context, Point2D screenPosition) {
        context.drawImage(image, screenPosition.getX(), screenPosition.getY());
    }

    public void debugDraw(GraphicsContext context, Point2D screenPosition) {
        this.draw(context, screenPosition);
        context.setStroke(Color.YELLOW);
        context.setLineWidth(2);
        context.strokeRect(screenPosition.getX(), screenPosition.getY(), taille.getX(), taille.getY());
    }
}
