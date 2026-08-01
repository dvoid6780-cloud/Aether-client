package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class Step extends Module {

    private final Setting height = Setting.number("Height", 1.0D, 0.5D, 2.5D, 0.1D);

    public Step() {
        super("Step", "Walk straight up blocks.", Category.MOVEMENT);
        this.addSettings(this.height);
    }

    @Override
    public void onTick() {
        mc.thePlayer.stepHeight = this.height.getFloat();
    }

    @Override
    public void onDisable() {
        if (mc.thePlayer != null) {
            mc.thePlayer.stepHeight = 0.5F;
        }
    }

    @Override
    public String getHudSuffix() {
        return String.format("%.1f", this.height.getNumber());
    }
}
