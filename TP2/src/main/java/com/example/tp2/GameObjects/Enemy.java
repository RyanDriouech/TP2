package com.example.tp2.GameObjects;

import com.example.tp2.Collidable;
import com.example.tp2.Despawnable;
import com.example.tp2.MainJavaFX;
import com.example.tp2.ResourcesManager;
import javafx.geometry.Point2D;

import java.util.Random;

public abstract class Enemy extends DamageableObject implements Collidable {
    protected double charge = -900;

    public double getCHARGE() {
        return this.charge;
    }
}
