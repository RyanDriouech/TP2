package com.example.tp2;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Classe utilitaire qui fournit une méthode pour dessiner une flèche sur
 * un GraphicsContext2D dans un Canvas JavaFX
 */
public class UtilitairesDessins {
    // Classe de méthodes static seulement, pas d'instances autorisées
    private UtilitairesDessins() {
    }

    /**
     * Dessine le vecteur fourni à partir d'un certain point sur l'écran.
     * <p>
     * Si le vecteur a un module de plus de 80, une longueur maximale de 80 est utilisée
     * (question d'éviter d'afficher des vecteurs inutilement trop gros sur toute la largeur de l'écran)
     *
     * @param origineEcran Point de départ du vecteur (en pixels, sur l'écran)
     * @param vecteur      Vecteur à dessiner avec une flèche
     * @param context      Contexte graphique du Canvas
     */
    public static void dessinerVecteurForce(Point2D origineEcran, Point2D vecteur, GraphicsContext context) {
        if (vecteur.getX() != vecteur.getX()) {
            throw new IllegalArgumentException("Erreur dans les maths, probablement due à une division par zéro");
        }

        double longueurMax = 80;
        double forceMax = 80;

        // Calcule la longueur du vecteur comme un pourcentage de la force maximale affichée
        double pourcentage = Math.clamp(vecteur.magnitude(), 0, forceMax) / forceMax;

        dessinerVecteur(
                origineEcran,
                vecteur.normalize().multiply(pourcentage * longueurMax),
                context);
    }

    private static void dessinerVecteur(Point2D origineEcran, Point2D vecteur, GraphicsContext context) {
        final double rayon = 1.5;
        var finEcran = origineEcran.add(vecteur);

        context.save();
        context.setStroke(Color.CORAL);
        context.setFill(Color.CORAL);
        context.setLineWidth(2);

        // Base du vecteur
        context.fillOval(
                origineEcran.getX() - rayon, origineEcran.getY() - rayon,
                rayon * 2, rayon * 2);

        // Magnitude proche de zéro : pas de tête de flèche
        if (vecteur.dotProduct(vecteur) < rayon * rayon) {
            context.restore();
            return;
        }

        // Corps de la flèche
        context.strokeLine(
                origineEcran.getX(), origineEcran.getY(),
                finEcran.getX(), finEcran.getY()
        );

        // Tête de la flèche
        context.translate(finEcran.getX(), finEcran.getY());
        context.rotate(Math.toDegrees(Math.atan2(vecteur.getY(), vecteur.getX())));
        context.fillPolygon(
                new double[]{
                        0, 10, 0
                },
                new double[]{
                        -10, 0, 10
                },
                3);

        context.restore();
    }

    public static void drawReversedImage(GraphicsContext context, Image image, double xPos, double yPos, double width) {
        draImageBySymetry(context, image, xPos, yPos, xPos + width / 2);
    }

    public static void draImageBySymetry(GraphicsContext context, Image image, double xPos, double yPos, double symmetryAxeX) {
        context.save();
        context.scale(-1, 1);
        context.translate(-2*symmetryAxeX, 0);
        context.drawImage(image, xPos, yPos);
        context.restore();
    }

    public static void drawRotatedImage(GraphicsContext context, Image image, double xPos, double yPos, double angle) {
        drawRotatedImage(context, image, xPos, yPos, image.getWidth(), image.getHeight(), angle);
    }

    public static void drawRotatedImage(GraphicsContext context, Image image, double xPos, double yPos, double width, double height, double angle) {
        //context.setFill(Color.RED);
        //context.fillOval(x-2, y-2, 4, 4);
        context.save();
        //The context rotate clockwise but we want to rotate it anticlockwise for convention
        context.rotate(-angle);
        double centerX = xPos+(width/2);
        double centerY = yPos+(height/2);
        context.drawImage(
                image,
                rotateShape(centerX, -centerY, angle).getX()-width/2,
                -rotateShape(centerX, -centerY, angle).getY()-height/2, //the ys are negative because the axe is pointing down where the convention is up
                width,
                height);
        //context.setFill(Color.LIGHTGREEN);
        //context.fillOval(rotateShape(cx, -cy, angle).getX()-w/2-2, -rotateShape(cx, -cy, angle).getY()-h/2-2, 4, 4);
        //context.fillOval(rotateShape(cx, -cy, angle).getX()+w/2-2, -rotateShape(cx, -cy, angle).getY()-h/2-2, 4, 4);
        //context.fillOval(rotateShape(cx, -cy, angle).getX()+w/2-2, -rotateShape(cx, -cy, angle).getY()+h/2-2, 4, 4);
        //context.fillOval(rotateShape(cx, -cy, angle).getX()-w/2-2, -rotateShape(cx, -cy, angle).getY()+h/2-2, 4, 4);
        context.restore();
        //context.setFill(Color.RED);
        //context.fillOval(cx-2, cy-2, 4, 4);
    }

    /**
     * The context turns at (0, 0), so we recalculate the position to simulate like it's rotate from the (x, y)
     * @param xPos The new x coordinate for the center rotation
     * @param yPos The new y coordinate for the center rotation (axe pointing up)
     * @param angle The angle of rotation
     * @return The new coordinate for the rotated object
     */
    public static Point2D rotateShape(double xPos, double yPos, double angle) {
        //System.out.println("x : "+x+",y :"+y);
        double distance = Math.hypot(xPos, yPos);
        double angle1 = Math.toDegrees(Math.atan2(yPos, xPos));
        //System.out.println(angle1);
        double angle2 = Math.toRadians(angle1-angle);
        //System.out.println(Math.toDegrees(angle2));

        double x2 = distance * Math.cos(angle2);
        double y2 = distance * Math.sin(angle2);
        //System.out.println("x : "+x2+",y :"+y2);
        return new Point2D(x2, y2);
    }
}
