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
        refreshPoints(x, y, w, h, angle);
        findMaxMin();
    }

    public void refreshPoints(double x, double y, double w, double h, double angle) {
        findxPoints(x, y, w, h, angle);
        findyPoints(x, y, w, h, angle);
    }

    private void findxPoints(double x, double y, double w, double h, double angle) {
        double cx = x+(w/2);
        double diagonale = Math.hypot(w/2, h/2);
        System.out.println("d = "+diagonale);
        double angle1 = Math.atan2(h, -w);
        System.out.println("angle = "+Math.toDegrees(angle1));
        double angle2 = Math.atan2(-h, -w);
        double angle3 = Math.atan2(h, w);
        double angle4 = Math.atan2(-h, w);
        xPoints = new double[]{cx+diagonale*Math.cos(Math.PI+angle-angle1), cx+diagonale*Math.cos(Math.PI+angle-angle2), cx+diagonale*Math.cos(Math.PI+angle-angle3), cx+diagonale*Math.cos(Math.PI+angle-angle4)};
        for (int i = 0; i < xPoints.length; i++) {
            System.out.println(xPoints[i]);
        }
    }

    private void findyPoints(double x, double y, double w, double h, double angle) {
        double cy = y+(h/2);
        double diagonale = Math.hypot(w/2, h/2);
        double angle1 = Math.atan2(h, -w);
        double angle2 = Math.atan2(h, w);
        double angle3 = Math.atan2(-h, -w);
        double angle4 = Math.atan2(-h, w);
        yPoints = new double[]{cy+diagonale*Math.cos(Math.PI+angle-angle1), cy+diagonale*Math.cos(Math.PI+angle-angle2), cy+diagonale*Math.cos(Math.PI+angle-angle3), cy+diagonale*Math.cos(Math.PI+angle-angle4)};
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
