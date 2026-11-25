package com.example.tp2.GameObjects;

import com.example.tp2.Camera;
import com.example.tp2.Collidable;
import com.example.tp2.GameController;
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

    protected Point2D taille;
    protected double angle = 0;
    protected Color color;
    protected Camera camera;

    public Point2D getPosition() {
        return position;
    }

    public Point2D getCenterPosition() {
        return new Point2D(position.getX()+(taille.getX()/2), position.getY()+(taille.getY()/2));
    }

    public void setPosition(Point2D pos) {
        position = pos;
    }

    public void setController(GameController controller) {
        this.controller = controller;
    }

    public Point2D getTaille() {
        return taille;
    }

    public void updatePhysics(double deltaTemps) {
        updateVelocity(deltaTemps);
        var newXPos = updateXPos(deltaTemps);
        var newYPos = updateYPos(deltaTemps);
        angle = updateAngle(deltaTemps);

        this.position = new Point2D(newXPos, newYPos);
    }

    protected void updateVelocity(double deltaTemps) {
        this.velocite = velocite.add(acceleration.multiply(deltaTemps));
        if (VELOCITE_MAX != -1) {
            var velocityDirection = this.velocite.normalize();
            var clampedVelocity = Math.clamp(velocite.magnitude(), 0, VELOCITE_MAX);
            this.velocite = velocityDirection.multiply(clampedVelocity);
        }
    }

    protected double updateXPos(double deltaTime) {
        return position.getX() + velocite.getX() * deltaTime;
    }

    protected double updateYPos(double deltaTime) {
        return position.getY() + velocite.getY() * deltaTime;
    }

    protected double updateAngle(double deltaTime) {return 0;}

    public boolean checkCollisions(GameObject otherObject) {
        if (!(this instanceof Collidable)) return false;

        return (
                this.position.getX() + this.taille.getX() >= otherObject.position.getX() &&
                this.position.getX() <= otherObject.position.getX() + otherObject.taille.getX() &&
                this.position.getY() + this.taille.getY() >= otherObject.position.getY() &&
                this.position.getY() <= otherObject.position.getY() + otherObject.taille.getY()
        );
    }

    public void draw(GraphicsContext context) {
        context.drawImage(image, position.getX(), position.getY());
    }

    public void debugDraw(GraphicsContext context) {
        this.draw(context);
        context.setStroke(Color.YELLOW);
        context.setLineWidth(2);
        context.strokeRect(position.getX(), position.getY(), taille.getX(), taille.getY());
    }
}
