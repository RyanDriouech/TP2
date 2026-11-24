package com.example.tp2;

import javafx.geometry.Point2D;

public class Camera {
    private Point2D worldPosition = new Point2D(0, 0);
    private GameController controller;

    public Point2D getWorldPosition() {
        return worldPosition;
    }

    public double getX() {
        return worldPosition.getX();
    }

    public double getY() {
        return worldPosition.getY();
    }

    public void reset() {
        worldPosition = new Point2D(0, 0);
    }

    public Camera(GameController controller) {
        this.controller = controller;
    }

    public void adjustPositionX(double x) {
        worldPosition = new Point2D(worldPosition.getX() + x, worldPosition.getY());
        worldPosition = new Point2D(Math.clamp(worldPosition.getX(), 0, MainJavaFX.LEVEL_WIDTH - MainJavaFX.SCREEN_WIDTH),
                worldPosition.getY());
        //System.out.println(position);
    }
}
