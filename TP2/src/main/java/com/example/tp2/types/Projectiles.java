package com.example.tp2.types;

import com.example.tp2.GameController;
import com.example.tp2.GameObjects.*;
import com.example.tp2.GameObjects.Projectiles.*;
import javafx.geometry.Point2D;

import java.util.Random;

public enum Projectiles {

    EtoileDeMer,
    TrioHippocampes,
    BoiteSardines,
    Hamecon,
    Anchor,
    ShockwaveTorpedo,

    MagneticTorpedo,
    FragTorpedo,
    SeaMine,
    Bullet;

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
            case MagneticTorpedo -> {
                return new MagneticTorpedo(position, controller, whatFiredIt);
            }
            case FragTorpedo -> {
                return new FragTorpedo(position, controller, whatFiredIt);
            }
            default -> {
                return new Projectile(position, controller, "null", whatFiredIt);
            }
        }
    }

    public static Projectiles getNewRandomProjectile(Projectiles projectile) {
        Random rng = new Random();

        //MagneticTorpedo est le premier des projectiles que le joueur ne peut pas accéder.
        int limit = MagneticTorpedo.ordinal() - 1;
        int currentIndex = projectile.ordinal();

        int newIndex = rng.nextInt(limit);

        newIndex = newIndex >= currentIndex ? newIndex + 1 : newIndex;

        return Projectiles.values()[newIndex];
    }
}
