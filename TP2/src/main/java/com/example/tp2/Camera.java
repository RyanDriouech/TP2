package com.example.tp2;

import javafx.geometry.Point2D;

public class Camera {
    private Point2D position = new Point2D(0, 0);
    private double xLimit;
    private GameController controller;

    public double getX() {
        return position.getX();
    }

    public double getY() {
        return position.getY();
    }

    public Camera(GameController controller, double xLimit) {
        this.controller = controller;
        this.xLimit = xLimit;
    }

    public void adjustPositionX(double x) {
        position = new Point2D(position.getX()+x, position.getY());
        position = new Point2D(Math.clamp(position.getX(), 0, MainJavaFX.LEVEL_WIDTH-MainJavaFX.SCREEN_WIDTH),
                position.getY());
        System.out.println(position);
        controller.refreshCamera();
    }
}
