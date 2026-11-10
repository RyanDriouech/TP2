package com.example.tp2;

import javafx.geometry.Point2D;

public class Camera {
    private Point2D position = new Point2D(0, 0);
    private double xLimit;
    private GameController controller;

    public double getX(double x) {
        return x-position.getX();
    }

    public double getY(double y) {
        return y-position.getY();
    }

    public Camera(GameController controller, double xLimit) {
        this.controller = controller;
        this.xLimit = xLimit;
    }

    public void adjustPositionX(double x) {
        position = new Point2D(position.getX()+x, position.getY());
        controller.refreshCamera();
    }
}
