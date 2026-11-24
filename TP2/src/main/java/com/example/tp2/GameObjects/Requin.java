package com.example.tp2.GameObjects;

public class Requin extends Enemy {

    @Override
    public void takeDamage(double damage, double addedSecondsOfInvul) {
        super.takeDamage(damage, addedSecondsOfInvul);
        if (this.healthPoints == 0) {
            controller.deleteObject(this);
        }
    }

    @Override
    public void manageCollision(GameObject otherObject) {

    }
}
