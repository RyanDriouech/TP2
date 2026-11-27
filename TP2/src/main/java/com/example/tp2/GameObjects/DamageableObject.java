package com.example.tp2.GameObjects;

public abstract class DamageableObject extends GameObject {
    protected double maxHealth = 100;
    protected double secondsOfInvulLeft = 0;

    protected double healthPoints;
    protected double lifespan = 0;
    protected double firedTime = 0;
    protected double timeSinceLastHit = 0;

    protected boolean invulnerable = false;

    @Override
    public void updatePhysics(double deltaTemps) {
        lifespan += deltaTemps;
        super.updatePhysics(deltaTemps);
        if (invulnerable) {
            updateInvul();
        }
    }

    public void setHealthPoints(double healthPoints) {
        this.healthPoints = healthPoints;
    }

    public double getPercentageHealth() {
        return healthPoints / maxHealth;
    }

    public void takeDamage(double damage, double addedSecondsOfInvul) {
        if (invulnerable) return;

        timeSinceLastHit = lifespan;
        secondsOfInvulLeft += addedSecondsOfInvul;
        this.healthPoints = Math.max(0, this.healthPoints - damage);
        invulnerable = true;
    }

    public void updateInvul() {
        if (lifespan - timeSinceLastHit > secondsOfInvulLeft) {
            secondsOfInvulLeft = 0;
            invulnerable = false;
        }
    }

    public void regenerateMaxHealth() {
        this.healthPoints = maxHealth;
    }
}