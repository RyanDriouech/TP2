package com.example.tp2.GameObjects.Enemies;

import com.example.tp2.GameController;
import com.example.tp2.GameObjects.GameObject;
import com.example.tp2.Hitbox;
import com.example.tp2.MainJavaFX;
import com.example.tp2.ResourcesManager;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.Random;

public class Piranha extends EnemyFish {
    public Piranha(double levelNumber, GameController controller) {
        super(levelNumber, controller.getCamera().getX(), controller);
        this.image = new Image("piranha.png", 120, 104, true, true);
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.maxHealth = 2;
    }
}
