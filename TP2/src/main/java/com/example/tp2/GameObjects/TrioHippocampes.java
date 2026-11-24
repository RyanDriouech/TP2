package com.example.tp2.GameObjects;

import com.example.tp2.GameController;
import javafx.geometry.Point2D;

import java.util.Random;

public class TrioHippocampes extends Projectile {
    private double amplitude;
    private double initialY;
    private double period;
    private double lifespan;

    public TrioHippocampes(Point2D position, GameController controller) {
        this(position);
        triplicate(controller);
    }

    public TrioHippocampes(Point2D position) {
        super(position, "hippocampe.png");
        this.velocite = new Point2D(500, 0);

        Random rng = new Random();
        this.amplitude = rng.nextInt(30, 61);
        boolean positive = rng.nextBoolean();
        this.amplitude = positive ? this.amplitude : -this.amplitude;

        this.period = rng.nextDouble(1, 3);
        this.initialY = position.getY();
    }

    @Override
    protected double updateYPos(double deltaTime) {
        this.lifespan += deltaTime;
        return this.amplitude * Math.sin(2 * Math.PI * this.lifespan / this.period) + this.initialY;
    }

    /**
     * add the two other hippocampes to objects of the game
     */
    private void triplicate(GameController controller) {
        for (int i = 0; i < 2; i++) {
            controller.addObject(new TrioHippocampes(worldPosition));
        }
    }
}
