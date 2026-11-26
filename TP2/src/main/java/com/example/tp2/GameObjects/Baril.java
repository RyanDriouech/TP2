package com.example.tp2.GameObjects;

import com.example.tp2.Collidable;
import com.example.tp2.Hitbox;
import com.example.tp2.MainJavaFX;
import com.example.tp2.types.Projectiles;
import com.example.tp2.types.Projectiles;
import com.example.tp2.types.Plan;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Random;

public class Baril extends GameObject implements Collidable {
    private static final double periode = 3;
    private Random random = new Random();
    private boolean estOuvert = false;
    private double currentTime;

    public Projectiles ouvrir(Projectiles currentProjectile) {
        estOuvert = true;
        this.image = new Image("baril-ouvert.png");
        return Projectiles.getNewRandomProjectile(currentProjectile);
    }

    public boolean checkIfOpen() {
        return estOuvert;
    }

    public Baril(double currentTime) {
        init(currentTime);
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), 0);
        this.velocite = new Point2D(0, 0);
        this.VELOCITE_MAX = -1;
        this.acceleration = new Point2D(0, 0);
    }

    public void init(double currentTime) {
        this.currentTime = currentTime;
        this.image = new Image("baril.png");
        position = new Point2D(MainJavaFX.getLevelWidth() * (random.nextDouble(1, 4) / 5), 0);
        estOuvert = false;
    }

    @Override
    protected double updateYPos(double deltaTime) {
        currentTime += deltaTime;
        //System.out.println(currentTime);
        return ((MainJavaFX.getLevelHeight() - taille.getY()) / 2) * Math.sin(2 * Math.PI * currentTime / periode) + ((MainJavaFX.getLevelHeight() - taille.getY()) / 2);
    }

    @Override
    public void draw(GraphicsContext context) {
        super.draw(context);
    }

    @Override
    public void manageCollision(GameObject otherObject) {
        if (otherObject instanceof Joueur && !estOuvert) {
            var newProjectile = this.ouvrir(controller.getCurrentProjectileType());
            controller.updateProjectileType(newProjectile);
        }
    }
}
