package com.example.tp2.GameObjects;

import com.example.tp2.Types.Projectiles;
import com.example.tp2.Types.Plan;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Random;

import static com.example.tp2.MainJavaFX.*;

public class Baril extends GameObject {
    private static final double periode = 3;
    private Random random = new Random();
    private boolean estOuvert = false;

    public Projectiles ouvrir(Projectiles currentProjectile) {
        estOuvert = true;
        this.image = new Image("baril-ouvert.png");
        return Projectiles.getNewRandomProjectile(currentProjectile);
    }

    public boolean checkIfOpen() {
        return estOuvert;
    }

    public Baril() {
        init();
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.velocite = new Point2D(0, 0);
        this.VELOCITE_MAX = -1;
        this.acceleration = new Point2D(0, 0);
    }

    public void init() {
        this.image = new Image("baril.png");
        position = new Point2D(LEVEL_WIDTH * (random.nextDouble(1, 4) / 5), 0);
        estOuvert = false;
    }

    @Override
    protected double updateYPos(double lifespan) {
        return ((LEVEL_HEIGHT - taille.getY()) / 2) * Math.sin(2 * Math.PI * lifespan / periode) + ((LEVEL_HEIGHT - taille.getY()) / 2);
    }

    @Override
    public void draw(GraphicsContext context) {
        super.draw(context);
    }
}
