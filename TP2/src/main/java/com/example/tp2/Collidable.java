package com.example.tp2;

import com.example.tp2.GameObjects.GameObject;

public interface Collidable {
    void manageCollision(GameObject otherObject);
}
