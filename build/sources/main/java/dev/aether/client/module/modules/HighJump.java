package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class HighJump extends Module {

    private final Setting power = Setting.number("Power", 1.5D, 1.0D, 3.0D, 0.1D);

    public HighJump() {
        super("HighJump", "Jump higher than vanilla.", Category.MOVEMENT);
        this.addSettings(this.power);
    }

    @Override
    public void onTick() {
        if (mc.gameSettings.keyBindJump.isKeyDown() && mc.thePlayer.onGround) {
            mc.thePlayer.motionY = 0.42D * this.power.getNumber();
        }
    }
}
