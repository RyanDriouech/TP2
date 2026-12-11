package com.example.tp2.GameObjects.Enemies;

import com.example.tp2.GameController;
import com.example.tp2.GameObjects.GameObject;
import com.example.tp2.MainJavaFX;
import com.example.tp2.ResourcesManager;
import javafx.geometry.Point2D;

public class Crab extends EnemyFish {
    public Crab(double levelNumber, GameController controller) {
        super(levelNumber, controller.getCamera().getX(), controller);
        this.image = ResourcesManager.getResizedImageFromPackage("/enemies/sad-crab.png", 60, 52);
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.healthPoints = 2;

        this.position = new Point2D(position.getX(), MainJavaFX.SCREEN_HEIGHT-taille.getY());
        this.velocite = new Point2D(0, 0);
        this.acceleration = new Point2D(-100, 0);
    }

    @Override
    public void manageCollision(GameObject otherObject) {

    }
}
