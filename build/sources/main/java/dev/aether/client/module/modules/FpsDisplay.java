package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;

public class FpsDisplay extends Module {

    public FpsDisplay() {
        super("FPS", "Shows current frames per second.", Category.HUD);
        this.setEnabled(true);
    }
}
