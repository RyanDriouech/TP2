package com.example.tp2.GameObjects;

import com.example.tp2.Collidable;

public abstract class Enemy extends DamageableObject implements Collidable {
    protected double charge = -900;

    public double getCHARGE() {
        return this.charge;
    }
}
