package com.example.tp2.GameObjects.Enemies;

import com.example.tp2.Camera;
import com.example.tp2.GameObjects.GameObject;
import com.example.tp2.GameObjects.Projectiles.FlakBullet;
import com.example.tp2.GameObjects.Projectiles.Torpedo;
import com.example.tp2.GameObjects.SeaMine;
import com.example.tp2.GameObjects.Projectiles.Bullet;
import com.example.tp2.Hitbox;
import com.example.tp2.MainJavaFX;
import com.example.tp2.types.Achievements;
import com.example.tp2.types.Projectiles;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Random;

public class UBoat extends Enemy {
    private int currentPhase = 1;
    private int torpedoesFired = 0;

    private double currentTime = 0;
    private double timeSinceLastFired = 0;
    private double nextMovementTime = 1;

    private double speed = 1;
    private double phase1DefXPos;
    private double marginOfError = 1;

    private Point2D destination;
    private final LinkedList<MovementDestination> queuedDestinations = new LinkedList<>();
    private Random rng = new Random();

    private final double PERIOD = 20;

    private int maxAttacks = 1;
    private final ArrayList<Attacks> currentAttacks = new ArrayList<>();

    private boolean battleStart = false;
    private boolean attacking = false;
    private boolean fired = false;
    private boolean returning = false;

    //Spawn positions: Measured relative to the U-Boat sprite.
    private final Point2D UPPER_TORP_TUBE_POS = new Point2D(72, 213);
    private final Point2D LOWER_TORP_TUBE_POS = new Point2D(84, 241);
    private final Point2D BOW_GUN_POS = new Point2D(655,130);
    private final Point2D STERN_GUN_POS = new Point2D(1239,130);
    private final Point2D MG_POS = new Point2D(1024,77);

    private final double PADDING = 10;
    private final double TORP_HEIGHT = 24;
    private double UPPER_FIRING_LIMIT = PADDING - UPPER_TORP_TUBE_POS.getY();
    private double LOWER_FIRING_LIMIT = MainJavaFX.getLevelHeight() - LOWER_TORP_TUBE_POS.getY() - PADDING - TORP_HEIGHT;

    private enum Attacks {
        TORPEDO(2,3),
        FLAK(0.3,5),
        MG(0.05,15),
        MINES(5,1);

        private double defCooldown;
        private double cooldownRemaining = 0;
        private double totalShots;
        private double shotsTaken = 0;

        Attacks(double defCooldown, int totalShots) {
            this.defCooldown = defCooldown;
            this.totalShots = totalShots;
        }

        private void fired() {
            shotsTaken++;
            cooldownRemaining = defCooldown;
        }

        private void updateCooldown(double deltaTime) {
            cooldownRemaining = Math.max(cooldownRemaining - deltaTime, 0);
        }

        private void resetShots() {
            this.shotsTaken = 0;
        }
    }

    public UBoat(Camera camera) {
        var cameraPositionX = camera.getX();
        this.maxHealth = 50;
        regenerateMaxHealth();
        this.image = new Image("uboat.png");
        this.taille = new Point2D(image.getWidth(), image.getHeight());
        this.phase1DefXPos = MainJavaFX.SCREEN_WIDTH * 2/3 + cameraPositionX;

        this.position = new Point2D(
                MainJavaFX.SCREEN_WIDTH + cameraPositionX,
                0
        );

        this.hitbox = new Hitbox(position.getX(), position.getY(), taille.getX(), taille.getY(), 0);
        this.velocite = new Point2D(0,0);
        this.acceleration = new Point2D(0,0);
        this.charge = this.charge * 10;
        this.camera = camera;

        queueDestination(phase1DefXPos, (MainJavaFX.SCREEN_HEIGHT - taille.getY()) / 2, 1);
        startMovement();
    }

    @Override
    public void updatePhysics(double deltaTemps) {
        currentTime += deltaTemps;
        manageBattle(deltaTemps);
        if (destination != null) checkDestination();
        super.updatePhysics(deltaTemps);
    }

    @Override
    protected void updateVelocity(double deltaTemps) {
        if (destination == null) {
            velocite = new Point2D(0,0);
        } else {
            if (returning) {
                destination = new Point2D(phase1DefXPos, calculateSine());
            }
            velocite = destination.subtract(position).multiply(speed);
        }
    }

    @Override
    protected double updateYPos(double deltaTime) {
        if (destination != null) {
            return super.updateYPos(deltaTime);
        }

        if (currentPhase == 2) {
            return position.getY();
        }

        return calculateSine();
    }

    private double calculateSine() {
        var sineWaveCenter = (UPPER_FIRING_LIMIT + LOWER_FIRING_LIMIT) / 2;
        var currentSine = Math.sin(2 * Math.PI * currentTime / PERIOD);
        var sineLimit = LOWER_FIRING_LIMIT - sineWaveCenter;

        return sineLimit * currentSine + sineWaveCenter;
    }

    public void manageBattle(double deltaTemps) {
        if (!battleStart) {
            return;
        }

        for (Attacks atk : Attacks.values()) {
            atk.updateCooldown(deltaTemps);
        }

        if (!currentAttacks.isEmpty()) {
            fireAttacks();
        }

        var cooldownBetweenAttacks = 3;

        if (currentTime < timeSinceLastFired + cooldownBetweenAttacks || currentAttacks.size() == maxAttacks) return;

        attacking = true;
        Attacks attack = Attacks.values()[rng.nextInt(Attacks.values().length)];
        switch (attack) {
            case TORPEDO -> prepTorpedoes();
            case MINES -> currentAttacks.add(Attacks.MINES);
            case FLAK -> currentAttacks.add(Attacks.FLAK);
            case MG -> currentAttacks.add(Attacks.MG);
        }

        System.out.println(currentAttacks);
        timeSinceLastFired = currentTime;
    }

    private void queueDestination(double xPos, double yPos, double timeUntilNextMovement) {
        var nextDestination = new MovementDestination(xPos, yPos, timeUntilNextMovement);
        this.queuedDestinations.add(nextDestination);
    }

    private void checkDestination() {
        if (Math.abs(destination.subtract(position).magnitude()) >= marginOfError) return;

        if (currentPhase == 2) {
            destination = null;
            return;
        }

        if (returning) {
            if (!battleStart) {battleStart = true;}
            timeSinceLastFired = currentTime;
            return;
        }

        if (attacking && !fired) {
            fired = true;
            fireAttacks();
        }

        if (currentTime < nextMovementTime) { return; }

        if (queuedDestinations.isEmpty()) {
            returnToDefaultPosition();
        } else {
            startMovement();
        }
    }

    private void startMovement() {
        if (queuedDestinations.isEmpty()) {
            System.out.println("No destination found");
            return;
        }

        fired = false;
        returning = false;
        var nextDestination = queuedDestinations.poll();
        this.destination = nextDestination.destination;
        this.nextMovementTime = currentTime + nextDestination.timeUntilNextMovement;
    }

    private void returnToDefaultPosition() {
        returning = true;
        speed = 2;
        marginOfError = 2;
    }

    private void prepTorpedoes() {
        currentAttacks.add(Attacks.TORPEDO);
        if (currentPhase == 2) {
            return;
        }
        for (int i = 0; i < Attacks.TORPEDO.totalShots; i++) {
            var firingYHeight = rng.nextDouble(UPPER_FIRING_LIMIT, LOWER_FIRING_LIMIT);
            queueDestination(phase1DefXPos, firingYHeight, Attacks.TORPEDO.defCooldown);
        }
        speed = 5;
        startMovement();
    }

    private void fireAttacks() {
        for (Attacks atk : Attacks.values()) {
            if (!currentAttacks.contains(atk)) {
                continue;
            }

            if (atk.cooldownRemaining != 0) {
                continue;
            }

            atk.fired();
            switch (atk) {
                case TORPEDO -> {
                    Point2D spawnPoint;
                    if (currentPhase == 1) {
                        spawnPoint = rng.nextInt(2) == 0 ? UPPER_TORP_TUBE_POS : LOWER_TORP_TUBE_POS;
                        spawnPoint = spawnPoint.add(position);
                    } else {
                        spawnPoint = new Point2D(
                                camera.getX() + MainJavaFX.SCREEN_WIDTH - 10,
                                rng.nextDouble(0, MainJavaFX.SCREEN_HEIGHT / 2)
                        );
                    }

                    Projectiles torpedoType = rng.nextInt(2) == 0 ? Projectiles.FragTorpedo : Projectiles.MagneticTorpedo;
                    controller.spawnProjectile(spawnPoint, torpedoType, this);
                }

                case MINES -> {
                    for (int i = 0; i < 2; i++) {
                        var firedMine = new SeaMine(controller, false, 250);
                        controller.addObject(firedMine);
                    }
                }

                case FLAK -> {
                    Point2D selectedGun;
                    if (currentPhase == 1) {
                        selectedGun = BOW_GUN_POS;
                    } else {
                        selectedGun = rng.nextInt(2) == 0 ? BOW_GUN_POS : STERN_GUN_POS;
                    }
                    controller.addObject(new FlakBullet(selectedGun.add(position), controller, this));
                }

                case MG -> controller.addObject(new Bullet(MG_POS.add(position), controller, this));
            }

            System.out.println(atk.shotsTaken + "/" + atk.totalShots);

            if (atk.totalShots <= atk.shotsTaken) {
                atk.resetShots();
                currentAttacks.remove(atk);
            }
        }
    }

    @Override
    public void takeDamage(double damage, double addedSecondsOfInvul) {
        super.takeDamage(damage, addedSecondsOfInvul);
        if (this.healthPoints == 25) {
            nextPhase();
        }

        if (this.healthPoints == 0) {
            controller.deleteObject(this);
            controller.disableCameraLock();
            Achievements.SUBMARINE_DESTROYER.setObtained(true);
        }
    }

    private void nextPhase() {
        currentPhase++;
        switch (currentPhase) {
            case 1 -> {}
            case 2 -> {
                battleStart = true;
                controller.setLimitLineX(MainJavaFX.SCREEN_WIDTH - controller.getJoueur().getTaille().getX() - 10);
                var distXBetweenGuns = Math.abs(STERN_GUN_POS.getX() - BOW_GUN_POS.getX());
                var gunToWallSpace = (MainJavaFX.SCREEN_WIDTH - distXBetweenGuns) / 2;
                var newXPos = controller.getCamera().getX() + gunToWallSpace - BOW_GUN_POS.getX();
                queueDestination(newXPos, taille.getY() * 7 / 8, 0);
                startMovement();
            }
        }
    }

    @Override
    public void manageCollision(GameObject otherObject) {

    }

    private class MovementDestination {
        private double timeUntilNextMovement;
        private Point2D destination;

        private MovementDestination(double xPos, double yPos, double timeUntilNextMovement) {
            this.timeUntilNextMovement = timeUntilNextMovement;
            this.destination = new Point2D(xPos, yPos);
        }
    }
}