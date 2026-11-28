package com.example.tp2.types;

import com.example.tp2.ResourcesManager;
import com.example.tp2.UtilitairesDessins;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public enum Skins {
    NONE("NONE", new Point2D(0, 0), null),
    STRIPPED_HAT("black_hat.png", new Point2D(10, -30), new Point2D(80, 60));

    private Image image;
    private Point2D position;
    private Point2D taille;

    Skins(String URL, Point2D position, Point2D taille) {
        if (!URL.equals("NONE") && taille == null) {
            this.image = ResourcesManager.getImageFromPackage("/skins/" + URL);
        } else if (!URL.equals("NONE")) {
            this.image = ResourcesManager.getResizedImageFromPackage("/skins/" + URL, taille.getX(), taille.getY());
        } else {
            this.image = null;
        }
        this.position = position;
        if (taille == null && image != null) {
            this.taille = new Point2D(image.getWidth(), image.getHeight());
        } else {
            this.taille = taille;
        }
    }

    public Image getImage() {
        return image;
    }

    public void draw(GraphicsContext context, Point2D position, boolean isFacingRight) {
        if (image != null) {
            if (isFacingRight) {
                context.drawImage(image, this.position.getX()+position.getX(), this.position.getY()+position.getY());
            } else {
                UtilitairesDessins.drawReversedImage(context, image, this.position.getX()+position.getX(), this.position.getY()+position.getY(), taille.getX());
            }
        }
    }
}
