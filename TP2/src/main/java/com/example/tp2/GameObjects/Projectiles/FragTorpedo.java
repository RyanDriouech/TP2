package com.example.tp2.GameObjects.Projectiles;

import com.example.tp2.GameController;
import com.example.tp2.GameObjects.GameObject;
import javafx.geometry.Point2D;

public class FragTorpedo extends Torpedo {
    private Point2D explosivePosition = new Point2D(15, 11);

    public FragTorpedo(Point2D position, GameController controller, GameObject whatFiredIt) {
        super(position, controller, "fragTorpedo.png", whatFiredIt);
        this.secondsOfInvul = 2;
        this.velocite = new Point2D(-400,0);
        this.VELOCITE_MAX = 400;
        this.acceleration = new Point2D(0,0);
        this.controller = controller;
    }
}
