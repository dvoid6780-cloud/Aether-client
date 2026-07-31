package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;

public class Coordinates extends Module {

    public Coordinates() {
        super("Coordinates", "Displays your XYZ position.", Category.HUD);
        this.setEnabled(true);
    }
}
