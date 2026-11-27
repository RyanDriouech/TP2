package com.example.tp2.GameObjects;

import com.example.tp2.*;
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
    protected Hitbox hitbox;
    protected double angle = 0;
    protected Color color;
    protected Camera camera;

    public Point2D getPosition() {
        return position;
    }

    public Point2D getCenterPosition() {
        return new Point2D(position.getX()+(taille.getX()/2), position.getY()+(taille.getY()/2));
    }

    public Point2D getEndPosition() {
        return new Point2D(position.getX()+taille.getX(), position.getY()+taille.getY());
    }

    public Point2D getVelocite() {
        return velocite;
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

    public Hitbox getHitbox() {return hitbox;}

    public void updatePhysics(double deltaTemps) {
        updateVelocity(deltaTemps);
        var newXPos = updateXPos(deltaTemps);
        var newYPos = updateYPos(deltaTemps);
        angle = updateAngle(deltaTemps);

        this.position = new Point2D(newXPos, newYPos);

        hitbox = updateHitbox();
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

    protected Hitbox updateHitbox() {return new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), angle);}

    public boolean checkCollisions(GameObject otherObject) {
        if (!(this instanceof Collidable)) return false;

        //if (hitbox.intersect(otherObject.getHitbox())) {System.out.println(true);}
        return hitbox.intersect(otherObject.getHitbox());
    }

    public void draw(GraphicsContext context) {
        UtilitairesDessins.drawRotatedImage(context, image, position.getX(), position.getY(), angle);
    }

    public void debugDraw(GraphicsContext context) {
        this.draw(context);
        context.setStroke(Color.YELLOW);
        context.setLineWidth(2);
        context.strokePolygon(hitbox.getxPoints(), hitbox.getyPoints(), hitbox.getxPoints().length);
        context.setFill(Color.RED);
        context.fillOval(hitbox.getxCenter()-2, hitbox.getyCenter()-2, 4, 4);
    }
}
