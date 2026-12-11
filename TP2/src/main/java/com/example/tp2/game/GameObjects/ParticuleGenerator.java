package com.example.tp2.game.GameObjects;

import com.example.tp2.game.Despawnable;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Random;

public class ParticuleGenerator extends GameObject implements Despawnable {
    private double lifespan;
    private Point2D spawnPosition;
    private double radiusMin;
    private double radiusMax;
    private double accelerationMin;
    private double accelerationMax;
    private double startAngle;
    private double endAngle;
    private Point2D endPosition;
    private double duration;
    private int frequency;
    
    private ArrayList<Particule> particules = new ArrayList<>();

    /**
     * Creates particules from a {@code spawnPosition} going at
     * an acceleration going from {@code accelerationMin} to {@code accelerationMax}
     * in an angle cone fading at an {@code endPosition} at a defined {@code duration}
     * @param spawnPosition The position where the particules spawn
     * @param radiusMin The minimum radius that a particule can have
     * @param radiusMax The maximum radius that a particule can have
     * @param accelerationMin The minimum acceleration that a particule can go
     * @param accelerationMax The maximum acceleration that a particule can go
     * @param startAngle The starting angle that a particule can go from (in degrees)
     * @param endAngle The ending angle that a particule can go from (in degrees)
     * @param endPosition The ending position that a particule can't go by
     * @param duration The duration of particule launcher
     * @param frequency The number of particules per seconds
     */
    public ParticuleGenerator(Point2D spawnPosition, double radiusMin, double radiusMax, double accelerationMin, double accelerationMax, double startAngle, double endAngle, Point2D endPosition, double duration, int frequency) {
        if (frequency <= 0) {throw new IllegalArgumentException("The number of particules must be positive and must not be nil");}
        this.spawnPosition = spawnPosition;
        this.radiusMin = Math.min(radiusMin, radiusMax);
        this.radiusMax = Math.max(radiusMin, radiusMax);
        this.accelerationMin = Math.min(accelerationMin, accelerationMax);
        this.accelerationMax = Math.max(accelerationMin, accelerationMax);
        this.startAngle = Math.min(startAngle, endAngle);
        this.endAngle =   Math.max(startAngle, endAngle);
        this.endPosition = endPosition;
        this.duration = duration;
        this.frequency = frequency;

        this.acceleration = new Point2D(0, 0);
        this.velocite = new Point2D(0, 0);
        this.position = spawnPosition;
        this.taille = new Point2D(0, 0);
    }

    @Override
    public void updatePhysics(double deltaTemps) {
        lifespan += deltaTemps;
        Random rng = new Random();

        double nbSecondsPerParticules = 1.0 / frequency;
        while (lifespan > nbSecondsPerParticules * particules.size()) {
            particules.add(
                    new Particule(
                            spawnPosition,
                            rng.nextDouble(radiusMin, radiusMax),
                            new Point2D(
                                    rng.nextDouble(accelerationMin, accelerationMax) * Math.cos(Math.toRadians(rng.nextDouble(startAngle, endAngle))),
                                    -rng.nextDouble(accelerationMin, accelerationMax) * Math.sin(Math.toRadians(rng.nextDouble(startAngle, endAngle)))
                            ),
                            endPosition,
                            duration,
                            this
                    )
            );
        }

        for (Particule particule : particules) {
            particule.updatePhysics(deltaTemps);
        }
    }

    @Override
    public double updateXPos(double spawnPositionX) {
        spawnPosition = new Point2D(spawnPositionX, spawnPosition.getY());
        return spawnPosition.getX();
    }

    @Override
    public double updateYPos(double spawnPositionY) {
        spawnPosition = new Point2D(spawnPosition.getX(), spawnPositionY);
        return spawnPosition.getY();
    }

    private void removeParticule(Particule particule) {
        particules.remove(particule);
    }

    @Override
    public void draw(GraphicsContext context) {
        for (Particule particule : particules) {
            particule.draw(context);
        }
    }

    @Override
    public void checkForDespawn() {
        if (lifespan > duration) {
            particules.clear();
        } else {
            for (int i = 0; i < particules.size(); i++) {
                particules.get(i).checkForDespawn();
            }
        }
    }

    private class Particule extends GameObject implements Despawnable {
        private double lifespan;
        private Point2D spawnPosition;
        private Point2D endPosition;
        private double duration;
        private ParticuleGenerator particuleGenerator;
        
        public Particule(Point2D spawnPosition, double radius, Point2D acceleration, Point2D endPosition, double duration, ParticuleGenerator particuleGenerator) {
            this.taille = new Point2D(radius * 2, radius * 2);
            this.spawnPosition = spawnPosition;
            this.position = new Point2D(spawnPosition.getX()-radius, spawnPosition.getY()-radius);
            this.velocite = new Point2D(0, 0);
            this.acceleration = acceleration;
            this.endPosition = new Point2D(endPosition.getX()-radius, endPosition.getY()-radius);
            this.duration = duration;
            this.particuleGenerator = particuleGenerator;
        }

        @Override
        public void updatePhysics(double deltaTemps) {
            lifespan += deltaTemps;
            super.updatePhysics(deltaTemps);
        }

        @Override
        public void checkForDespawn() {
            if (
                    lifespan > duration ||
                    spawnPosition.distance(position) > spawnPosition.distance(endPosition)
            ) {
                particuleGenerator.removeParticule(this);
            }
        }

        @Override
        public void draw(GraphicsContext context) {
            context.setFill(Color.color(0.8, 0.8, 1, 0.2));
            context.fillOval(position.getX(), position.getY(), taille.getX(), taille.getY());
        }
    }
}
