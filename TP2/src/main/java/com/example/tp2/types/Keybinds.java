package com.example.tp2.types;

import javafx.scene.input.KeyCode;

public enum Keybinds {
    MOVING_RIGHT(KeyCode.RIGHT),
    MOVING_LEFT(KeyCode.LEFT),
    MOVING_UP(KeyCode.UP),
    MOVING_DOWN(KeyCode.DOWN),
    FIRING_PROJECTILE(KeyCode.SPACE);

    private KeyCode code;

    Keybinds(KeyCode code) {
        this.code = code;
    }

    public KeyCode getCode() {
        return code;
    }

    public void setCode(KeyCode code) {
        this.code = code;
    }
}
