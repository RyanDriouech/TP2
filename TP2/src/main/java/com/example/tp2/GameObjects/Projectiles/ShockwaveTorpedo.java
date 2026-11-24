package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.GameController;
import com.example.tp2.GameObjects.GameObject;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;

import javax.management.AttributeNotFoundException;

public class ShockwaveTorpedo extends Projectile {
    private static double[] accelerations_spike_time = {3, 3.5, 4, 4.5, 5};
    private double index_acc_spike = 1;
    private double lifespan;

    public ShockwaveTorpedo(Point2D position, GameController controller, GameObject whatFiredIt) {
        super(position, /*"shockwaveTorpedo_icon*/"fragTorpedo.png", whatFiredIt);
        this.velocite = new Point2D(0,0);
        this.VELOCITE_MAX = -1;
        this.acceleration = new Point2D(0,0);
        this.controller = controller;
    }

    @Override
    protected double updateXPos(double deltaTime) {
        this.lifespan += deltaTime;
        if (lifespan > accelerations_spike_time[0] && lifespan < accelerations_spike_time[1]) {
            setAccelerationSpike(1);
        } else if (lifespan < accelerations_spike_time[2]) {
            setAccelerationSpike(2);
        } else if (lifespan < accelerations_spike_time[3]) {
            setAccelerationSpike(3);
        } else if (lifespan < accelerations_spike_time[4]) {
            setAccelerationSpike(4);
        } else if (lifespan > accelerations_spike_time[4]) {
            setAccelerationSpike(5);
        }
        return super.updateXPos(deltaTime);
    }

    private void setAccelerationSpike(int new_index) {
        if (index_acc_spike == new_index) {
            switch (new_index) {
                case 1 -> acceleration = new Point2D(acceleration.getX() + 100, 0);
                case 2 -> acceleration = new Point2D(acceleration.getX() + 500, 0);
                case 3 -> acceleration = new Point2D(acceleration.getX() + 800, 0);
                case 4 -> acceleration = new Point2D(acceleration.getX() + 1200, 0);
                case 5 -> acceleration = new Point2D(acceleration.getX() + 10000, 0);
                //default -> throw new AttributeNotFoundException("ShockwaveTorpedo index acceleration spike time not found");
            }
            System.out.println(acceleration);
            index_acc_spike++;
        }
    }

    @Override
    public void draw(GraphicsContext context) {
        context.save();
        context.scale(-1, 1);
        context.translate(-2*position.getX()-taille.getX(), 0);
        context.drawImage(image, position.getX(), position.getY());
        context.restore();
    }
}
