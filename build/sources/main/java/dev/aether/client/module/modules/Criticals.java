package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;
import org.lwjgl.input.Mouse;

public class Criticals extends Module {

    private final Setting mode = Setting.mode("Mode", "Mini-Jump", "Mini-Jump", "Hop");
    private final Setting height = Setting.number("Height", 0.1D, 0.05D, 0.42D, 0.01D);

    public Criticals() {
        super("Criticals", "Tries to force critical hits.", Category.COMBAT);
        this.addSettings(this.mode, this.height);
    }

    @Override
    public void onTick() {
        if (mc.currentScreen != null || !mc.thePlayer.onGround) {
            return;
        }
        if (!Mouse.isButtonDown(0) && !mc.gameSettings.keyBindAttack.isKeyDown()) {
            return;
        }
        if (mc.objectMouseOver == null || mc.objectMouseOver.entityHit == null) {
            return;
        }
        if (this.mode.isMode("Hop")) {
            mc.thePlayer.jump();
        } else {
            mc.thePlayer.motionY = this.height.getNumber();
        }
    }

    @Override
    public String getHudSuffix() {
        return this.mode.getMode();
    }
}
