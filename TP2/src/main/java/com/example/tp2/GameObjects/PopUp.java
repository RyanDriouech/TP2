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
import javafx.scene.text.Font;

public class PopUp extends GameObject implements Despawnable {
    private String titre;
    private Point2D imageSize;
    private String description;
    private double lifespan = 0;
    private double duration = 5;

   //public PopUp(String titre, String URL, String description) {
   //
   //}

    public PopUp (Achievements achievement) {
        this.titre = achievement.getName();
        this.image = achievement.getImage();

        this.taille = new Point2D(10*titre.length(), 50);

        double ratio = image.getWidth()/image.getHeight();
        this.imageSize = new Point2D(ratio*50, 50);

        this.position = new Point2D(MainJavaFX.SCREEN_WIDTH, 0);
        this.velocite = new Point2D(0, 0);
        this.acceleration = new Point2D(0, 0);
        updateHitbox();
    }

    @Override
    protected double updateXPos(double deltaTime) {
        lifespan += deltaTime;
        double intensite;
        double part;
        if (lifespan < duration / 4) {
            part = duration / 4;
            intensite = taille.getX() * 2 / part;
        } else if (lifespan > 3 * duration / 4) {
            part = 3 * duration / 4;
            intensite = taille.getX() * 6 / part;
        } else {
            part = 0;
            intensite = 0;
        }
        return intensite*Math.abs(lifespan-part)+controller.getCamera().getX()+MainJavaFX.SCREEN_WIDTH-(taille.getX()*2);
    }

    @Override
    public void draw(GraphicsContext context) {
        context.setFill(Color.color(0.25, 0.25, 0.25, 0.75));
        context.fillRect(position.getX(), position.getY(), 2*taille.getX(), taille.getY()+19);

        context.setFill(Color.WHITE);
        context.setFont(Font.font(20));
        context.fillText(titre, position.getX()+3, position.getY()+19);

        UtilitairesDessins.drawRotatedImage(context, image, position.getX()+3, position.getY()+19, imageSize.getX(), imageSize.getY(), 0);
    }

    @Override
    public void checkForDespawn() {
        if (lifespan > duration) {
            flagForDespawn();
        }
    }
}
