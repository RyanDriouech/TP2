package com.example.tp2.types;

import javafx.scene.input.KeyCode;

public enum Keybinds {
    MOVING_RIGHT(KeyCode.D),
    MOVING_LEFT(KeyCode.A),
    MOVING_UP(KeyCode.W),
    MOVING_DOWN(KeyCode.S),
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
