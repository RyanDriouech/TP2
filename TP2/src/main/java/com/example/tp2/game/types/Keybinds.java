package com.example.tp2.game.types;

import javafx.scene.input.KeyCode;

public enum Keybinds {
    //PLAYER CONTROLS
    MOVING_RIGHT(KeyCode.RIGHT, "Move Right"),
    MOVING_LEFT(KeyCode.LEFT, "Move Left"),
    MOVING_UP(KeyCode.UP, "Move Up"),
    MOVING_DOWN(KeyCode.DOWN, "Move Down"),
    FIRING_PROJECTILE(KeyCode.SPACE, "Fire"),

    //DEBUG CONTROLS
    TOGGLE_DEBUG(KeyCode.X, "Debug Mode"),
    REGEN_TO_MAX(KeyCode.R, "Max Regen"),
    SKIP_LEVEL(KeyCode.T, "Skip Level"),
    SKIP_TO_END(KeyCode.Y, "Skip to Level End"),
    TAKE_DAMAGE(KeyCode.BACK_SPACE, "Take Damage"),
    SHOW_ELEC_FORCES(KeyCode.F, "Show Forces"),
    SHOW_POP_UP(KeyCode.TAB, "Generate pop-up"),

    //DEBUG: SWITCH PROJECTILES
    SWITCH_TO_ETOILE(KeyCode.Q, "Etoile"),
    SWITCH_TO_HIPPOCAMPES(KeyCode.G,  "Hippocampes"),
    SWITCH_TO_SARDINES(KeyCode.E,   "Boites"),
    SWITCH_TO_HAMCON(KeyCode.EQUALS, "Hamecon"),
    SWITCH_TO_SHOCK_TORP(KeyCode.O, "Shockwave Torpedo"),
    SWITCH_TO_ANCHOR(KeyCode.Z,  "Anchor"),
    SWITCH_TO_FISH_NET(KeyCode.J,  "Fishing net");

    private KeyCode code;
    private String description;

    Keybinds(KeyCode code, String description) {
        this.code = code;
        this.description = description;
    }

    public KeyCode getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public void setCode(KeyCode code) {
        this.code = code;
    }
}
