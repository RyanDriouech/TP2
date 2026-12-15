package com.example.tp2.GameObjects.Enemies;

import com.example.tp2.GameController;
import com.example.tp2.ResourcesManager;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;

public class Pufferfish extends EnemyFish {
    boolean hasBeenTouched = false;

    public Pufferfish(double levelNumber, GameController controller) {
        super(levelNumber, controller.getCamera().getX(), controller);
        this.image = ResourcesManager.getResizedImageFromPackage("/enemies/pufferfish.png", 60, 52);
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.healthPoints = 1;
        this.DAMAGE = 5;
    }

    @Override
    public void takeDamage(double damage, double addedSecondsOfInvul) {
        super.takeDamage(damage, addedSecondsOfInvul);
        if (this.healthPoints == 0) {
            if (hasBeenTouched) {
                flagForDespawn();
            } else {
                hasBeenTouched = true;
                this.image = ResourcesManager.getResizedImageFromPackage ("/enemies/pufferfish.png", 240, 208);
                this.taille = new Point2D(image.getWidth(), image.getHeight());
                this.healthPoints = 4;
                this.DAMAGE = 25;
            }
        }
    }
}
