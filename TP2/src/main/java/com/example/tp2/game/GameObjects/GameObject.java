package com.example.tp2.game.GameObjects;

import com.example.tp2.game.Camera;
import com.example.tp2.game.GameController;
import com.example.tp2.game.Hitbox;
import com.example.tp2.game.UtilitairesDessins;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public abstract class GameObject {
    protected Point2D position;
    protected Point2D velocite;
    protected double velociteMax = -1;
    protected Point2D acceleration;
    protected transient GameController controller;
    protected Image image;
    private boolean flaggedForDespawn;

    protected Point2D taille;
    protected Hitbox hitbox;
    protected double angle = 0;
    protected Camera camera;

    public void flagForDespawn() {
        flaggedForDespawn = true;
    }

    public boolean isFlaggedForDespawn() {
        return flaggedForDespawn;
    }

    public Point2D getPosition() {
        return position;
    }

    public Point2D getCenterPosition() {
        return position.add(taille.multiply(0.5));
    }

    public Point2D getEndPosition() {
        return position.add(taille);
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
        updateAngle(deltaTemps);

        var newXPos = updateXPos(deltaTemps);
        var newYPos = updateYPos(deltaTemps);
        this.position = new Point2D(newXPos, newYPos);

        updateHitbox();
    }

    protected void updateVelocity(double deltaTemps) {
        this.velocite = velocite.add(acceleration.multiply(deltaTemps));
        if (velociteMax != -1) {
            var velocityDirection = this.velocite.normalize();
            var clampedVelocity = Math.clamp(velocite.magnitude(), 0, velociteMax);
            this.velocite = velocityDirection.multiply(clampedVelocity);
        }
    }

    protected double updateXPos(double deltaTime) {
        return position.getX() + velocite.getX() * deltaTime;
    }

    protected double updateYPos(double deltaTime) {
        return position.getY() + velocite.getY() * deltaTime;
    }

    protected void updateAngle(double deltaTime) {}

    protected void updateHitbox() {hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), angle);}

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
