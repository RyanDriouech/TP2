package com.example.tp2;

import java.util.Arrays;

//SUBJECT TO CHANGE BY OLIVER
public class Hitbox {
    private double[] xPoints;
    private double[] yPoints;
    private double xMin = Double.MAX_VALUE, xMax = -Double.MAX_VALUE;
    private double yMin = Double.MAX_VALUE, yMax = -Double.MAX_VALUE;
    private double xCenter, yCenter;
    private double[] pentes;
    private double[] ordonneeOrigine;

    public double getX(int i) {
        return xPoints[i];
    }

    public double getY(int i) {
        return yPoints[i];
    }

    public double[] getxPoints() {
        return xPoints;
    }

    public double[] getyPoints() {
        return yPoints;
    }

    public double getxCenter() {
        return xCenter;
    }

    public double getyCenter() {
        return yCenter;
    }

    /**
     * {@code NOTICE} : the polygon that you need to enter must be convex
     */
    public Hitbox(double[] xPoints, double[] yPoints, double angle) {
        if (xPoints.length != yPoints.length) {throw new IndexOutOfBoundsException("There isn't as many x points as there is y points");}
        if (findSamePoints(xPoints, yPoints)) {throw new IllegalArgumentException("There is two coordinates at the same place");}
        setPoints(xPoints, yPoints, angle);

        findEquation();
        findMaxMin();
    }

    private void setPoints(double[] xPoints, double[] yPoints, double angle) {
        this.xPoints = xPoints;
        this.yPoints = yPoints;
        findCenterPoints();
        for (int i = 0; i < xPoints.length; i++) {
            double diagonale = Math.hypot((yPoints[i]-yCenter), (xPoints[i]-xCenter));
            double anglei = Math.atan2((yPoints[i]-yCenter), (xPoints[i]-xCenter));
            xPoints[i] = xCenter+diagonale*Math.cos(anglei+Math.toRadians(-angle));
            yPoints[i] = yCenter+diagonale*Math.sin(anglei+Math.toRadians(-angle));
        }
    }

    private boolean findSamePoints(double[] xPoints, double[] yPoints) {
        for (int j = 0; j < yPoints.length; j++) {
            for (int i = j+1; i < xPoints.length; i++) {
                if (xPoints[i] == xPoints[j] && yPoints[i] == yPoints[j]) {
                    return true;
                }
            }
        }
        return false;
    }

    public Hitbox(double x, double y, double w, double h, double angle) {
        setPoints(x, y, w, h, angle);
        findCenterPoints();
        findEquation();
        findMaxMin();
    }

    public void setPoints(double x, double y, double w, double h, double angle) {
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

    /**
     * Find the center point by doing the average of all the points
     */
    private void findCenterPoints() {
        xCenter = 0; yCenter = 0;
        for (int i = 0; i < xPoints.length; i++) {
            xCenter += xPoints[i];
            yCenter += yPoints[i];
        }
        xCenter /= xPoints.length;
        yCenter /= yPoints.length;
        //System.out.println("x = "+xCenter+",y = "+yCenter);
    }

    private void findEquation() {
        pentes = new double[xPoints.length];
        ordonneeOrigine = new double[yPoints.length];
        for (int i = 0; i < xPoints.length; i++) {
            int i2 = i+1;
            if (i2 == xPoints.length) {i2 = 0;}
            double x1 = xPoints[i], x2 = xPoints[i2], y1 = yPoints[i], y2 = yPoints[i2];
            if (x1 > x2) {x2 = xPoints[i]; x1 = xPoints[i2]; y2 = yPoints[i]; y1 = yPoints[i2];}
            double m = (y2-y1)/(x2-x1);
            double b = Double.isFinite(m) ? y1 - m*x1 : x1;//if there is no equation for y, we change to x = b
            //System.out.println("m = "+m+", b = "+b);
            pentes[i] = m; ordonneeOrigine[i] = b;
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
            yMax >= otherHitbox.yMin &&
            yMin <= otherHitbox.yMax
        )) {
            return false;
        }
        for (int i = 0; i < otherHitbox.xPoints.length; i++) {
            if (containsPoint(otherHitbox.getX(i), otherHitbox.getY(i))) {
                return true;
            }
        }
        for (int i = 0; i < xPoints.length; i++) {
            if (otherHitbox.containsPoint(xPoints[i], yPoints[i])) {
                return true;
            }
        }
        return false;
    }

    private boolean containsPoint(double x, double y) {
        boolean contains = true;
        for (int i = 0; i < pentes.length; i++) {
            double m = pentes[i], b = ordonneeOrigine[i];
            if (Double.isInfinite(m)) {
                switch (greater(xCenter, b)) {
                    case 1 -> { //center to the right of the i side
                        if (greater(x, b) < 0) {
                            contains = false;
                        }
                    }
                    case -1 -> {//center to the left of the i side
                        if (greater(x, b) > 0) {
                            contains = false;
                        }
                    }
                    //case 0 -> ;
                }
            } else if (Math.signum(m) == 0) {
                switch (greater(yCenter, b)) {
                    case 1 -> { //center below of the i side
                        if (greater(y, b) < 0) {
                            contains = false;
                        }
                    }
                    case -1 -> {//center above of the i side
                        if (greater(y, b) > 0) {
                            contains = false;
                        }
                    }
                    //case 0 -> ;
                }
            } else if (Math.signum(m) == -1) {
                switch (greater(yCenter, m*xCenter+b)) {
                    case 1 -> { //center below of the i side
                        if (greater(y, m*x+b) < 0) {
                            contains = false;
                        }
                    }
                    case -1 -> {//center above of the i side
                        if (greater(y, m*x+b) > 0) {
                            contains = false;
                        }
                    }
                    //case 0 -> ;
                }
            } else if (Math.signum(m) == 1) {
                switch (greater(yCenter, m*xCenter+b)) {
                    case 1 -> { //center below of the i side
                        if (greater(y, m*x+b) < 0) {
                            contains = false;
                        }
                    }
                    case -1 -> {//center above of the i side
                        if (greater(y, m*x+b) > 0) {
                            contains = false;
                        }
                    }
                    //case 0 -> ;
                }
            }
        }
        return contains;
    }

    /**
     * Verify if a side is greater than another
     * @param a The left side
     * @param b The right side
     * @return 1 if a > b
     * <p>-1 a < b</p>
     * <p>0 a = b</p>
     */
    public static int greater(double a, double b) {
        double MARGIN_OF_ERROR = 1e-9;
        if (a > b + MARGIN_OF_ERROR) {
            return 1;
        } else if (a < b - MARGIN_OF_ERROR) {
            return -1;
        } else {
            return 0;
        }
    }

    @Override
    public String toString() {
        return "Hitbox{" +
                "xPoints=" + Arrays.toString(xPoints) +
                ", yPoints=" + Arrays.toString(yPoints) +
                ", xCenter=" + xCenter +
                ", yCenter=" + yCenter +
                '}';
    }
}
