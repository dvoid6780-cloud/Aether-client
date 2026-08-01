package dev.aether.client.module;

import java.awt.Color;

public enum Category {

    COMBAT("Combat", new Color(0xE2574C)),
    MOVEMENT("Movement", new Color(0x4CC2E2)),
    RENDER("Render", new Color(0xE2C24C)),
    PLAYER("Player", new Color(0xB07CE2)),
    WORLD("World", new Color(0x5DE28A)),
    HUD("HUD", new Color(0x9AA3AD));

    private final String displayName;
    private final Color color;

    Category(String displayName, Color color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public Color getColor() {
        return this.color;
    }
}
