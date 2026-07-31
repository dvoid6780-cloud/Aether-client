package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;
import org.lwjgl.input.Keyboard;

public class Sprint extends Module {

    private final Setting omni = Setting.bool("Omni-directional", true);

    public Sprint() {
        super("Sprint", "Keeps you sprinting.", Category.MOVEMENT, Keyboard.KEY_LCONTROL);
        this.addSettings(this.omni);
    }

    @Override
    public void onTick() {
        boolean moving = this.omni.getBoolean()
                ? (mc.thePlayer.moveForward != 0.0F || mc.thePlayer.moveStrafing != 0.0F)
                : mc.thePlayer.moveForward > 0.0F;

        if (moving && !mc.thePlayer.isSneaking() && !mc.thePlayer.isCollidedHorizontally) {
            mc.thePlayer.setSprinting(true);
        }
    }

    @Override
    public void onDisable() {
        if (mc.thePlayer != null) {
            mc.thePlayer.setSprinting(false);
        }
    }
}
