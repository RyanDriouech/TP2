package com.example.tp2.game.types;

import com.example.tp2.game.ResourcesManager;
import com.example.tp2.game.UtilitairesDessins;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public enum Skins {
    NONE("NONE", new Point2D(0, 0), null),
    FEDORA_HAT("fedora_hat.png", new Point2D(12, -32), new Point2D(80, 60)),
    SUNGLASSES("sunglasses.png", new Point2D(50, 0), new Point2D(80, 60)),
    OXYGEN_MASK("oxygen_mask.png", new Point2D(50, -22), new Point2D(70, 100));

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

    public void draw(GraphicsContext context, Point2D position, Point2D taille, double angle, boolean isFacingRight) {
        if (image != null) {
            if (isFacingRight) {
                UtilitairesDessins.drawRotatedImage(context, image, this.position.getX()+position.getX(), this.position.getY()+position.getY(), angle);
            } else {
                UtilitairesDessins.drawRotatedReversedBySymmetryImage(
                        context,
                        image,
                        this.position.getX()+position.getX(),
                        this.position.getY()+position.getY(),
                        taille.getX(),
                        taille.getY(),
                        position.getX() + taille.getX() / 2,
                        true,
                        angle
                );
            }
        }
    }

    @Override
    public String toString() {
        String name = this.name().toLowerCase().replace('_', ' ');
        name = name.toUpperCase().charAt(0)+name.substring(1);
        return name;
    }
}
