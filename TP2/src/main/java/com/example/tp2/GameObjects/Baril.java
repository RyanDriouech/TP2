package com.example.tp2.GameObjects;

import com.example.tp2.Type;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Random;

import static com.example.tp2.MainJavaFX.*;

public class Baril extends GameObject {
    private static final double periode = 3;
    private Random random = new Random();
    private boolean wasTaken = false;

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
        wasTaken = false;
    }

    public Type.Projectiles getNewProjectile(Type.Projectiles currentProjectile) {
        if (wasTaken) return currentProjectile;
        wasTaken = true;
        var rng = new Random();
        this.image = new Image("baril-ouvert.png");
        Type.Projectiles newProjectile;

        do {
            newProjectile = Type.Projectiles.values()[rng.nextInt(Type.Projectiles.values().length)];
        } while (newProjectile == currentProjectile);

        return newProjectile;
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
