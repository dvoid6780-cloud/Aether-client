package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;

public class NoBob extends Module {

    public NoBob() {
        super("NoBob", "Disables view bobbing while walking.", Category.RENDER);
    }

    @Override
    public void onEnable() {
        mc.gameSettings.viewBobbing = false;
    }

    @Override
    public void onDisable() {
        mc.gameSettings.viewBobbing = true;
    }
}
