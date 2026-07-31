package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import org.lwjgl.input.Keyboard;

public class Fullbright extends Module {

    private float previousGamma = 1.0F;

    public Fullbright() {
        super("Fullbright", "Maximum brightness everywhere.", Category.RENDER, Keyboard.KEY_B);
    }

    @Override
    public void onEnable() {
        this.previousGamma = mc.gameSettings.gammaSetting;
        mc.gameSettings.gammaSetting = 100.0F;
    }

    @Override
    public void onDisable() {
        mc.gameSettings.gammaSetting = this.previousGamma;
    }
}
