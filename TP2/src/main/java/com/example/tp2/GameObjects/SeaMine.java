package com.example.tp2.GameObjects;

import com.example.tp2.Collidable;
import com.example.tp2.GameController;
import com.example.tp2.GameObjects.Projectiles.Projectile;
import com.example.tp2.Hitbox;
import com.example.tp2.MainJavaFX;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.ArrayList;
import java.util.Random;

public class SeaMine extends GameObject {
    public class Maillon extends GameObject implements Collidable {
        private SeaMine seaMine;

        public Maillon(Point2D position, Point2D ratio, SeaMine seaMine) {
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
    }

    private ArrayList<Maillon> maillons = new ArrayList<>();

    private boolean attached = true;

    public SeaMine(GameController controller) {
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
        initMaillons();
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
                this
        );

        maillons.add(newMaillon);
        controller.addObject(newMaillon);
    }

    private void destroyMaillon(Maillon destroyedMaillon) {
        maillons.remove(destroyedMaillon);
        controller.deleteObject(destroyedMaillon);
        if (attached) {
            attached = false;
            acceleration = new Point2D(0, -100);
            for (Maillon maillon : maillons) {
                if (maillon.position.getY() >= destroyedMaillon.position.getY()) {
                    maillon.acceleration = new Point2D(0, 100);
                } else {
                    maillon.acceleration = new Point2D(0, -100);
                }

            }
        }
    }

    @Override
    public boolean checkCollisions(GameObject otherObject) {
        for (Maillon maillon : maillons) {
            maillon.checkCollisions(otherObject);
        }
        return super.checkCollisions(otherObject);
    }

    @Override
    public void draw(GraphicsContext context) {
        super.draw(context);
        for (Maillon maillon : maillons) {
            maillon.draw(context);
        }
    }
}
