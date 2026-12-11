package com.example.tp2.game;

import javafx.geometry.Point2D;

public class Camera {
    private Point2D position = new Point2D(0, 0);
    private transient GameController controller;

    public double getX() {
        return position.getX();
    }

    public double getY() {
        return position.getY();
    }

    public void setController(GameController controller) {this.controller = controller;}

    public void reset() {
        position = new Point2D(0, 0);
    }

    public Camera(GameController controller) {
        this.controller = controller;
    }

    public void adjustPositionX(double x) {
        position = new Point2D(position.getX() + x, position.getY());
        position = new Point2D(Math.clamp(position.getX(), 0, MainJavaFX.getLevelWidth() - MainJavaFX.SCREEN_WIDTH),
                position.getY());
        controller.refreshCamera();
    }
}
