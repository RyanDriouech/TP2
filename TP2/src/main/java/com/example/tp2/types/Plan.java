package com.example.tp2.types;

import com.example.tp2.GameObjects.Enemy;

public enum Plan {
    ACCUEIL, GAMEPLAY, INFOS, ACHIEVEMENTS, TEST;

    public Enemy testBoss;

    public Plan set(Enemy boss) {
        testBoss = boss;
        return TEST;
    }

    public Enemy getTestBoss() {
        return testBoss;
    }
}