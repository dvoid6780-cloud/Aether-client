package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class NoSlow extends Module {

    private final Setting items = Setting.bool("Items", true);
    private final Setting soulSand = Setting.bool("Soul Sand", false);

    public NoSlow() {
        super("NoSlow", "Removes slowdown while eating or blocking.", Category.MOVEMENT);
        this.addSettings(this.items, this.soulSand);
    }

    @Override
    public void onTick() {
        if (this.items.getBoolean() && mc.thePlayer.isUsingItem()) {
            mc.thePlayer.movementInput.moveForward *= 5.0F;
            mc.thePlayer.movementInput.moveStrafe *= 5.0F;
        }
        if (this.soulSand.getBoolean() && mc.thePlayer.onGround) {
            mc.thePlayer.motionX *= 1.08D;
            mc.thePlayer.motionZ *= 1.08D;
        }
    }
}
