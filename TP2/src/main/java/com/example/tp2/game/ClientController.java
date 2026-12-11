package com.example.tp2.game;

import com.example.tp2.game.GameObjects.Joueur;
import com.example.tp2.game.types.Projectiles;
import com.example.tp2.game.types.Skins;

public class ClientController {
    private Joueur joueur;
    private Projectiles currentProjectileType;
    private Skins currentSkin;

    public Joueur getJoueur() {
        return joueur;
    }

    public Projectiles getCurrentProjectileType() {
        return currentProjectileType;
    }

    public Skins getCurrentSkin() {
        return currentSkin;
    }

    public ClientController(Joueur joueur, Projectiles currentProjectileType, Skins currentSkin) {
        this.joueur = joueur;
        this.currentProjectileType = currentProjectileType;
        this.currentSkin = currentSkin;
    }

    @Override
    public String toString() {
        return "ClientController{" +
                "joueur=" + joueur +
                ", currentProjectileType=" + currentProjectileType +
                ", currentSkin=" + currentSkin +
                '}';
    }
}
