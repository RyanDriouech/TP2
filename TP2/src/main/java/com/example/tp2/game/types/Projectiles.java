package com.example.tp2.game.types;

import com.example.tp2.game.GameController;
import com.example.tp2.game.GameObjects.*;
import com.example.tp2.game.GameObjects.Projectiles.*;
import javafx.geometry.Point2D;

import java.util.Random;

public enum Projectiles {

    EtoileDeMer(1,0.5,1),
    TrioHippocampes(1,1.5,0.5),
    BoiteSardines(2,1,1.5),
    Hamecon(0.5, 1.5, 1),
    Anchor(5, 3, 2.5),
    ShockwaveTorpedo(5, 2, 2.5),
    FishingNet(0, 2, 2);

    private double cooldown;
    private double damage;
    private double invulTime;

    Projectiles(double damage, double cooldown, double invulTime) {
        this.damage = damage;
        this.cooldown = cooldown;
        this.invulTime = invulTime;
    }

    public double getCooldown() {
        return cooldown;
    }

    public String getImagePath() {
        String imagePath = "/projectiles";
        switch (this) {
            case EtoileDeMer -> {
                return imagePath + "/etoile.png";
            }
            case TrioHippocampes -> {
                return imagePath + "/hippocampe.png";
            }
            case BoiteSardines -> {
                return imagePath + "/sardines.png";
            }
            case Hamecon -> {
                return imagePath + "/hamecon.png";
            }
            case Anchor -> {
                return imagePath + "/anchor.png";
            }
            case ShockwaveTorpedo -> {
                return imagePath + "/shockwaveTorpedo_icon.png";
            }
            case FishingNet -> {
                return imagePath + "/fishing-net.png";
            }
            default -> {
                return "null.png";
            }
        }
    }

    public static Projectile getProjectile(Projectiles type, Point2D position, GameController controller, GameObject whatFiredIt) {
        switch (type) {
            case EtoileDeMer -> {
                return new EtoileDeMer(position, controller, whatFiredIt);
            }
            case TrioHippocampes -> {
                return new TrioHippocampes(position, controller, whatFiredIt);
            }
            case BoiteSardines -> {
                return new BoiteSardines(position, controller, whatFiredIt);
            }
            case Hamecon -> {
                return new Hamecon(position, controller, whatFiredIt);
            }
            case Anchor -> {
                return new Anchor(position, controller, whatFiredIt);
            }
            case ShockwaveTorpedo -> {
                return new ShockwaveTorpedo(position, controller, whatFiredIt);
            }
            case FishingNet -> {
                return new FishingNet(position, controller, whatFiredIt);
            }
            default -> {
                return new Projectile(position, controller, "null", whatFiredIt);
            }
        }
    }

    public static Projectiles getNewRandomProjectile(Projectiles projectile) {
        Random rng = new Random();

        int currentIndex = projectile.ordinal();

        int newIndex = rng.nextInt(Projectiles.values().length - 1);

        newIndex = newIndex >= currentIndex ? newIndex + 1 : newIndex;

        return Projectiles.values()[newIndex];
    }
}
