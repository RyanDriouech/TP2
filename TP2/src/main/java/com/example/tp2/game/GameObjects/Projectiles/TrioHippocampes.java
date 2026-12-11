package com.example.tp2.game.GameObjects.Projectiles;

import com.example.tp2.game.GameController;
import com.example.tp2.game.GameObjects.GameObject;
import javafx.geometry.Point2D;

import java.util.Random;

public class TrioHippocampes extends Projectile {
    private double amplitude;
    private double initialY;
    private double period;
    private double lifespan;

    public TrioHippocampes(Point2D position, GameController controller, GameObject whatFiredIt) {
        this(position, controller, whatFiredIt, true);
        triplicate(controller);
    }

    public TrioHippocampes(Point2D position, GameController controller, GameObject whatFiredIt, boolean PLACEHOLDER) {
        super(position, controller, "hippocampe.png", whatFiredIt);
        this.velocite = new Point2D(800, 0);

        Random rng = new Random();
        this.amplitude = rng.nextInt(30, 61);
        boolean positive = rng.nextBoolean();
        this.amplitude = positive ? this.amplitude : -this.amplitude;

        this.damage = 1;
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
            var newHippocampe = new TrioHippocampes(position, controller, this.whatFiredIt, true);
            controller.addObject(newHippocampe);
        }
    }
}
