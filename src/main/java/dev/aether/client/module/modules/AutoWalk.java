package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import net.minecraft.client.settings.KeyBinding;

public class AutoWalk extends Module {

    public AutoWalk() {
        super("AutoWalk", "Holds the forward key for you.", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), mc.currentScreen == null);
    }

    @Override
    public void onDisable() {
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), false);
    }
}
