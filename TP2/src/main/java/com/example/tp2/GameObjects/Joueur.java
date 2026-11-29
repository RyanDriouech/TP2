package com.example.tp2.GameObjects;

import com.example.tp2.*;
import com.example.tp2.types.Keybinds;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

import static com.example.tp2.MainJavaFX.SCREEN_HEIGHT;

public class Joueur extends DamageableObject {
    private final double CHARGE = -50;
    private final double COOLDOWN = 0.5;
    private final double ACCELERATION_RATE = 1000;

    private double velociteAngle;

    //booleans
    private boolean inCooldown = false, isMoving = false, isFacingRight = true, isAnchored = false;

    public void setAnchored(boolean anchored) {
        isAnchored = anchored;
    }

    public boolean crossFinishLine() {
        return position.getX() > camera.getX() + MainJavaFX.SCREEN_WIDTH - taille.getX() - 1;
    }

    public void reset() {
        position = new Point2D(0, SCREEN_HEIGHT / 2 - taille.getY() / 2);
        velocite = new Point2D(VELOCITE_MAX, 0);
        invulnerable = false;
    }

    public void pushedBack() {
        if (isFacingRight) {
            velocite = new Point2D(velocite.getX() - 500, velocite.getY());
            velociteAngle = 180;
        }
    }

    public Joueur() {
        this.healthPoints = 100;
        this.taille = new Point2D(102, 90);
        this.position = new Point2D(0, SCREEN_HEIGHT / 2 - this.taille.getY() / 2);
        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), 0);
        this.VELOCITE_MAX = 400;
        this.velocite = new Point2D(VELOCITE_MAX, 0);
        this.acceleration = new Point2D(0, 0);
        velociteAngle = 0;
    }

    @Override
    public void setController(GameController controller) {
        super.setController(controller);
        this.camera = controller.getCamera();
    }

    @Override
    public void updatePhysics(double deltaTemps) {
        //System.out.println(lifespan+", "+firedTime+", "+inCooldown);
        if (!isAnchored) {
            mouvement();
            super.updatePhysics(deltaTemps);
        } else {
            updateHitbox();
        }
        adjustPosition();
        tirerBalle();
    }

    @Override
    protected void updateAngle(double deltaTime) {
        angle += velociteAngle * deltaTime;
        if (Math.abs(angle) > 360) {
            velociteAngle = 0;
            angle = 0;
        }
    }

    private void mouvement() {
        boolean haut = Input.isKeyPressed(Keybinds.MOVING_UP.getCode());
        boolean bas = Input.isKeyPressed(Keybinds.MOVING_DOWN.getCode());
        boolean gauche = Input.isKeyPressed(Keybinds.MOVING_LEFT.getCode());
        boolean droite = Input.isKeyPressed(Keybinds.MOVING_RIGHT.getCode());

        double newAccelerationX, newAccelerationY;

        if (haut) {
            newAccelerationY = -ACCELERATION_RATE;
        } else if (bas) {
            newAccelerationY = ACCELERATION_RATE;
        } else { //Pas de flèche appuyée
            newAccelerationY = -ACCELERATION_RATE * Math.signum(velocite.getY()) * velocite.magnitude() / VELOCITE_MAX;
        }

        isMoving = true;

        if (gauche) {
            isFacingRight = false;
            newAccelerationX = -ACCELERATION_RATE;
        } else if (droite) {
            isFacingRight = true;
            newAccelerationX = ACCELERATION_RATE;
        } else { //Pas de flèche appuyée
            isMoving = false;
            newAccelerationX = -ACCELERATION_RATE * Math.signum(velocite.getX()) * velocite.magnitude() / VELOCITE_MAX;
        }

        acceleration = new Point2D(newAccelerationX, newAccelerationY);
    }

    private void adjustPosition() {
        double xLimit;
        if (!controller.isCameraLocked()) {
            xLimit = MainJavaFX.SCREEN_WIDTH - taille.getX();
            double dx = position.getX() - camera.getX() - controller.getLimitLineX() < 0 ?
                    0 :
                    position.getX() - camera.getX() - controller.getLimitLineX();
            camera.adjustPositionX(dx);
        } else {
            xLimit = controller.getLimitLineX();
        }

        position = new Point2D(
                Math.clamp(
                        position.getX(),
                        camera.getX(),
                        camera.getX() + xLimit
                ),
                Math.clamp(
                        position.getY(),
                        camera.getY(),
                        camera.getY() + SCREEN_HEIGHT - taille.getY()
                )
        );
        //System.out.println(dx);
        //position = new Point2D(
        //        Math.clamp(this.position.getX(), 0, xLimit),
        //        Math.clamp(this.position.getY(), 0, SCREEN_HEIGHT - this.taille.getY())
        //);
    }

    private void tirerBalle() {
        boolean space = Input.isKeyPressed(Keybinds.FIRING_PROJECTILE.getCode());

        if (lifespan - firedTime > COOLDOWN) {
            inCooldown = false;
        }

        if (!space || inCooldown) return;

        controller.spawnProjectile(getCenterPosition(), controller.getCurrentProjectileType(), this);

        firedTime = lifespan;
        inCooldown = true;
    }

    @Override
    public void draw(GraphicsContext context) {
        String URL;

        if (!invulnerable) {
            if (isMoving) {
                URL = "gontrand-avant.png";
            } else {
                URL = "gontrand.png";
            }
        } else {
            URL = "gontrand-outch.png";
        }

        if (!(invulnerable && ((lifespan-timeSinceLastHit) * 4 % 2 < 0.5))) {
            this.image = ResourcesManager.getImageFromPackage("/gontrand/" + URL);
            if (isFacingRight) {
                UtilitairesDessins.drawRotatedImage(context, image, position.getX(), position.getY(), angle);
            } else {
                UtilitairesDessins.drawReversedImage(context, image, position.getX(), position.getY(), taille.getX());
            }
            controller.getCurrentSkin().draw(context, position, taille, angle, isFacingRight);
        }
    }

    public double getCHARGE() {
        return CHARGE;
    }

    @Override
    public void takeDamage(double damage, double addedSecondsOfInvul) {
        super.takeDamage(damage, addedSecondsOfInvul);
        if (healthPoints == 0) controller.sendGameOver();
    }
}
