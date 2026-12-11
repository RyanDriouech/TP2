package com.example.tp2.game.GameObjects;

import com.example.tp2.game.*;
import com.example.tp2.game.GameObjects.Enemies.Enemy;
import com.example.tp2.game.GameObjects.Projectiles.Projectile;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import java.util.ArrayList;
import java.util.Random;

import static com.example.tp2.game.MainJavaFX.SCREEN_HEIGHT;
import static com.example.tp2.game.MainJavaFX.SCREEN_WIDTH;

public class SeaMine extends GameObject implements Collidable, Despawnable, Explodable {
    public class Maillon extends GameObject implements Collidable, Despawnable {
        private transient SeaMine seaMine;

        public Maillon(Point2D position, Point2D ratio, GameController controller, SeaMine seaMine) {
            this.controller = controller;
            this.camera = controller.getCamera();
            this.seaMine = seaMine;
            this.image = new Image("maillon.png");
            this.taille = new Point2D(image.getWidth() * ratio.getX(), image.getHeight() * ratio.getY());
            this.position = new Point2D(
                    position.getX() - (taille.getX() / 2),
                    position.getY() - (taille.getY() / 2)
            );
            this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), 0);
            this.velocite = new Point2D(0, 0);
            this.acceleration = new Point2D(0, 0);
            this.image = new Image("maillon.png", taille.getX(), taille.getY(), true, true);
        }

        @Override
        public void manageCollision(GameObject otherObject) {
            if (otherObject instanceof Projectile) {
                seaMine.destroyMaillon(this);
            }
        }

        @Override
        public void checkForDespawn() {
            if (
                    position.getY() > camera.getY() + SCREEN_HEIGHT ||
                    getEndPosition().getY() < camera.getY()
            ) {
                seaMine.destroyMaillon(this);
            }
        }
    }

    private final double DAMAGE = 50;
    private final double SECONDS_OF_INVUL = 5;
    private double explosiveForce;

    private ArrayList<Maillon> maillons = new ArrayList<>();

    private boolean attached = true;
    private boolean hasMaillons;

    public SeaMine(GameController controller, boolean withMaillons, double explosiveForce) {
        this(controller, withMaillons);
        this.explosiveForce = explosiveForce;
        var rng = new Random();
        this.position = new Point2D(
                rng.nextDouble(camera.getX() + SCREEN_WIDTH / 3, camera.getX() + 2 * SCREEN_WIDTH / 3),
                -taille.getY()
        );

        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), 0);

        this.velocite = new Point2D(
                rng.nextDouble(-100, 100),
                100
        );
    }

    public SeaMine(GameController controller, boolean withMaillons) {
        this.controller = controller;
        this.camera = controller.getCamera();

        var rng = new Random();
        this.taille = new Point2D(125, 125);
        this.position = new Point2D(
                MainJavaFX.SCREEN_WIDTH - 10 + camera.getX(),
                rng.nextDouble(MainJavaFX.SCREEN_HEIGHT / 5, MainJavaFX.SCREEN_HEIGHT * 4 / 5)
        );
        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), 0);
        this.velocite = new Point2D(0, 0);
        this.acceleration = new Point2D(0, 0);
        this.image = new Image("seamine.png", taille.getX(), taille.getY(), true, true);
        this.explosiveForce = this.taille.getX();
        if (withMaillons) {
            hasMaillons = true;
            initMaillons();
        } else {
            hasMaillons = false;
        }
    }

    private void initMaillons() {
        Point2D ratio = new Point2D(
                taille.getX() / new Image(image.getUrl()).getWidth(),
                taille.getY() / new Image(image.getUrl()).getHeight()
        );

        do {
            addMaillon(ratio);
        } while (maillons.getLast().getEndPosition().getY() < MainJavaFX.SCREEN_HEIGHT);
    }

    private void addMaillon(Point2D ratio) {
        var yPosition = maillons.isEmpty() ?
                getEndPosition().getY() :
                maillons.getLast().getEndPosition().getY() + maillons.getLast().getTaille().getY() / 4;

        var newMaillon = new Maillon(
                new Point2D(
                        getCenterPosition().getX(),
                        yPosition
                ),
                ratio,
                controller,
                this
        );

        maillons.add(newMaillon);
        controller.addObject(newMaillon);
    }

    private void destroyMaillon(Maillon destroyedMaillon) {
        maillons.remove(destroyedMaillon);
        destroyedMaillon.flagForDespawn();
        if (!attached) {
            return;
        }

        attached = false;
        acceleration = new Point2D(0, -100);
        for (Maillon maillon : maillons) {
            var accelerationDirection = maillon.position.getY() >= destroyedMaillon.position.getY() ? 100 : -100;
            maillon.acceleration = new Point2D(0, accelerationDirection);
        }
    }

    @Override
    public boolean checkCollisions(GameObject otherObject) {
        if (hasMaillons) {
            for (Maillon maillon : maillons) {
                maillon.checkCollisions(otherObject);
            }
        }
        return Collidable.super.checkCollisions(otherObject);
    }

    @Override
    public void draw(GraphicsContext context) {
        super.draw(context);
        for (Maillon maillon : maillons) {
            maillon.draw(context);
        }
    }

    @Override
    public void manageCollision(GameObject otherObject) {
        if (!(otherObject instanceof Joueur || otherObject instanceof Projectile)) {
            return;
        }

        if (otherObject instanceof Projectile projectile && projectile.getWhatFiredIt() instanceof Enemy) {
            return;
        }

        if (attached && hasMaillons) {
            for (Maillon maillon : maillons) {
                maillon.acceleration = new Point2D(0, 100);
            }
            attached = false;
        }

        detonate(controller,1, SECONDS_OF_INVUL);
    }

    @Override
    public void checkForDespawn() {
        boolean xDespawn = getEndPosition().getX() < camera.getX();
        boolean yDespawn = hasMaillons ?
                getEndPosition().getY() < camera.getY() :
                getEndPosition().getY() > camera.getY() + SCREEN_HEIGHT;

        if (xDespawn || yDespawn) {
            flagForDespawn();
        }
    }

    @Override
    public Point2D calculateWarheadPosition() {
        return getCenterPosition();
    }

    @Override
    public double getExplosivePower() {
        return explosiveForce;
    }

    @Override
    public double getDamage() {
        return DAMAGE;
    }
}
