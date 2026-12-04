package com.example.tp2.GameObjects.Enemies;

import com.example.tp2.GameController;
import com.example.tp2.MainJavaFX;
import com.example.tp2.ResourcesManager;
import com.example.tp2.UtilitairesDessins;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import static com.example.tp2.MainJavaFX.SCREEN_HEIGHT;

public class Piranha extends EnemyFish {
    private static double NEW_VELOCITE = 450;

    private boolean isFacingRight = false;

    public Piranha(double levelNumber, GameController controller) {
        super(levelNumber, controller.getCamera().getX(), controller);
        this.image = ResourcesManager.getResizedImageFromPackage("/enemies/piranha.png", 120, 104);
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.healthPoints = 2;
    }

    @Override
    public void draw(GraphicsContext context) {
        if (!isFacingRight) {
            context.drawImage(image, position.getX(), position.getY());
        } else {
            UtilitairesDessins.drawReversedImage(context, image, position.getX(), position.getY(), taille.getX());
        }
    }

    @Override
    public void checkForDespawn() {
        if (getEndPosition().getX() < camera.getX()) {
            isFacingRight = true;
            angle = -Math.atan2(controller.getJoueur().getCenterPosition().getY()-getCenterPosition().getY(), controller.getJoueur().getCenterPosition().getX()-getCenterPosition().getX());
            velocite = new Point2D(NEW_VELOCITE*Math.cos(angle), -NEW_VELOCITE*Math.sin(angle));
            acceleration = new Point2D(0, 0);
        }
        if (
                position.getX() > camera.getX() + MainJavaFX.SCREEN_WIDTH ||
                getEndPosition().getY() < camera.getY() ||
                position.getY() > camera.getY() + SCREEN_HEIGHT
        ) {
            flagForDespawn();
        }
        if (isHooked && hookPos.getY() < camera.getY()) {
            position = new Point2D(hookPos.getX(), position.getY()-10);
            isPulled = true;
        }
    }
}
