package com.example.tp2;

import javafx.geometry.BoundingBox;

//SUBJECT TO CHANGE BY OLIVER
public class Hitbox {
    private double[] xPoints;
    private double[] yPoints;
    private double xMin = Double.MAX_VALUE, xMax = -Double.MAX_VALUE;
    private double yMin = Double.MAX_VALUE, yMax = -Double.MAX_VALUE;

    public double getY(int i) {
        return yPoints[i];
    }

    public double getX(int i) {
        return xPoints[i];
    }

    public double[] getxPoints() {
        return xPoints;
    }

    public double[] getyPoints() {
        return yPoints;
    }

    public Hitbox(double[] xPoints, double[] yPoints) {
        if (xPoints.length != yPoints.length) {throw new IndexOutOfBoundsException("There isn't as many x points as there is y points");}
        this.xPoints = xPoints;
        this.yPoints = yPoints;
        findMaxMin();
    }

    public Hitbox(double x, double y, double w, double h, double angle) {
        findPoints(x, y, w, h, angle);
        findMaxMin();
    }

    public void findPoints(double x, double y, double w, double h, double angle) {
        xPoints = new double[4];
        yPoints = new double[4];
        double cx = x+(w/2);
        double cy = y+(h/2);
        int[] fx = {-1, 1, 1, -1};
        int[] fy = {-1, -1, 1, 1};
        for (int i = 0; i < 4; i++) {
            double xr = UtilitairesDessins.rotateShape(cx, -cy, angle).getX() + fx[i] * w / 2;
            double yr = -UtilitairesDessins.rotateShape(cx, -cy, angle).getY() + fy[i] * h / 2;
            double cxr = xr/*+(w/2)*/;
            double cyr = yr/*+(h/2)*/;
            xPoints[i] = UtilitairesDessins.rotateShape(cxr, -cyr, -angle).getX()/* + fx[i] * w / 2*/;
            yPoints[i] = -UtilitairesDessins.rotateShape(cxr, -cyr, -angle).getY()/* + fy[i] * h / 2*/;
        }
    }
    
    private void findMaxMin() {
        for (double x : xPoints) {
            if (x < xMin) {
                xMin = x;
            }
            if (x > xMax) {
                xMax = x;
            }
        }
        for (double y : yPoints) {
            if (y < yMin) {
                yMin = y;
            }
            if (y > yMax) {
                yMax = y;
            }
        }
    }

    public boolean intersect(Hitbox otherHitbox) {
        if (!(
            xMax >= otherHitbox.xMin &&
            xMin <= otherHitbox.xMax &&
            yMax >= otherHitbox.xMin &&
            yMin <= otherHitbox.xMax
        )) {
            return false;
        }
        return true;
    }
}
