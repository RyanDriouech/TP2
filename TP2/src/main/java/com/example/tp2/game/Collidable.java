package com.example.tp2.game;

import com.example.tp2.game.GameObjects.GameObject;

public interface Collidable {
    void manageCollision(GameObject otherObject);

    default boolean checkCollisions(GameObject otherObject) {
        if (!(this instanceof GameObject object)) {
            System.out.println("ERROR: Collidable is only applicable to GameObject.");
            return false;
        }

        return object.getHitbox().intersect(otherObject.getHitbox());
    }
}
