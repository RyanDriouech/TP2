package com.example.tp2.GameObjects;

import com.example.tp2.Despawnable;
import com.example.tp2.MainJavaFX;
import com.example.tp2.ResourcesManager;
import com.example.tp2.UtilitairesDessins;
import com.example.tp2.types.Achievements;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class PopUp extends GameObject implements Despawnable {
    private String titre;
    private Image image;
    private String description;
    private double lifespan = 0;
    private double duration = 5;

   //public PopUp(String titre, String URL, String description) {
   //
   //}

    public PopUp (Achievements achievement) {
        this.titre = achievement.getName();
        this.image = achievement.getImage();

        this.taille = new Point2D(50, 50);
        this.position = new Point2D(MainJavaFX.SCREEN_WIDTH, 0);
        this.velocite = new Point2D(0, 0);
        this.acceleration = new Point2D(0, 0);
    }

    @Override
    protected double updateXPos(double deltaTime) {
        lifespan += deltaTime;
        double intensite = taille.getX()/(duration/2);
        return intensite*Math.abs(lifespan-duration/2)+controller.getCamera().getX()+MainJavaFX.SCREEN_WIDTH-taille.getX();
    }

    @Override
    public void draw(GraphicsContext context) {
        double ratio = image.getWidth()/image.getHeight();
        context.setFill(Color.WHITE);
        context.fillText(titre, position.getX(), position.getY());
        UtilitairesDessins.drawRotatedImage(context, image, position.getX(), position.getY(), ratio*taille.getY(), taille.getY(), 0);
    }

    @Override
    public void checkForDespawn() {
        if (lifespan > duration) {
            flagForDespawn();
        }
    }
}
