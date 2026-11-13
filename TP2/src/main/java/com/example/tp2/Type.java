package com.example.tp2;

import com.example.tp2.GameObjects.BoiteSardines;
import com.example.tp2.GameObjects.EtoileDeMer;
import com.example.tp2.GameObjects.Projectile;
import com.example.tp2.GameObjects.TrioHippocampes;
import javafx.geometry.Point2D;

public enum Type {
    ;

    public enum Plan {
        ACCUEIL, GAMEPLAY, INFOS
    }

    public enum Projectiles {
        EtoileDeMer, TrioHippocampes, BoiteSardines;

        public String getImagePath() {
            String imagePath = "/projectiles";
            switch (this) {
                case EtoileDeMer     -> {return imagePath+"/etoile.png";}
                case TrioHippocampes -> {return imagePath+"/hippocampe.png";}
                case BoiteSardines   -> {return imagePath+"/sardines.png";}
                default              -> {return            "null.png";}
            }
        }

        public static Projectile getProjectile(Type.Projectiles type, Point2D position, GameController controller) {
            switch (type) {
                case EtoileDeMer -> {
                    return new EtoileDeMer(position);
                }
                case TrioHippocampes -> {
                    return new TrioHippocampes(position, controller);
                }
                case BoiteSardines -> {
                    return new BoiteSardines(position, controller);
                }
                default -> {
                    return new Projectile(position, "null");
                }
            }
        }
    }
}
