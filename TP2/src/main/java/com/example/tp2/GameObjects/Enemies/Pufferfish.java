package com.example.tp2.GameObjects.Enemies;

import com.example.tp2.GameController;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;

public class Pufferfish extends EnemyFish {
    public Pufferfish(double levelNumber, GameController controller) {
        super(levelNumber, controller.getCamera().getX(), controller);
        this.image = new Image("pufferfish.png", 120, 104, true, true);
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.maxHealth = 4;
    }
}
