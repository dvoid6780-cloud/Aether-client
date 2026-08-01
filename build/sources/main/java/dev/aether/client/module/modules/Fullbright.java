package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class Fullbright extends Module {

    private final Setting gamma = Setting.number("Gamma", 100, 10, 100, 5);
    private float previousGamma = 1.0F;

    public Fullbright() {
        super("Fullbright", "Maximum brightness everywhere.", Category.RENDER);
        this.addSettings(this.gamma);
    }

    @Override
    public void onEnable() {
        this.previousGamma = mc.gameSettings.gammaSetting;
        mc.gameSettings.gammaSetting = this.gamma.getFloat();
    }

    @Override
    public void onTick() {
        mc.gameSettings.gammaSetting = this.gamma.getFloat();
    }

    @Override
    public void onDisable() {
        mc.gameSettings.gammaSetting = this.previousGamma;
    }
}
