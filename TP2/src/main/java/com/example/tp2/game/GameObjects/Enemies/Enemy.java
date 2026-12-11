package com.example.tp2.game.GameObjects.Enemies;

import com.example.tp2.game.Collidable;
import com.example.tp2.game.GameObjects.DamageableObject;

public abstract class Enemy extends DamageableObject implements Collidable {
    protected double charge = -900;

    public double getCHARGE() {
        return this.charge;
    }
}
