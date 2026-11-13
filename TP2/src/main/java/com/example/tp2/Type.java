package com.example.tp2;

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
                case EtoileDeMer -> {
                    return imagePath + "/etoile.png";
                }
                case TrioHippocampes -> {
                    return imagePath + "/hippocampe.png";
                }
                case BoiteSardines -> {
                    return imagePath + "/sardines.png";
                }
                default -> {
                    return "null.png";
                }
            }
        }
    }
}
