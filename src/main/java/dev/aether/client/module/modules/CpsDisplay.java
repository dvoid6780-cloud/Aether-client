package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class CpsDisplay extends Module {

    public final Setting rightClicks = Setting.bool("Right Clicks", true);

    public CpsDisplay() {
        super("CPS", "Shows your clicks per second.", Category.HUD);
        this.addSettings(this.rightClicks);
    }
}
