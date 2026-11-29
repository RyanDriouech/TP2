package com.example.tp2.types;

import com.example.tp2.GameObjects.Enemies.Enemy;

public enum Plan {
    ACCUEIL, GAMEPLAY, INFOS, OPTIONS, STATS, TEST;

    public Enemy testBoss;

    public Plan set(Enemy boss) {
        testBoss = boss;
        return TEST;
    }

    public Enemy getTestBoss() {
        return testBoss;
    }
}