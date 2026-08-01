package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class Velocity extends Module {

    private final Setting horizontal = Setting.number("Horizontal", 0, 0, 100, 5);
    private final Setting vertical = Setting.number("Vertical", 0, 0, 100, 5);

    public Velocity() {
        super("Velocity", "Reduces the knockback you take.", Category.COMBAT);
        this.addSettings(this.horizontal, this.vertical);
    }

    @Override
    public void onTick() {
        if (mc.thePlayer.hurtTime <= 0) {
            return;
        }
        double h = this.horizontal.getNumber() / 100.0D;
        double v = this.vertical.getNumber() / 100.0D;
        mc.thePlayer.motionX *= h;
        mc.thePlayer.motionZ *= h;
        if (mc.thePlayer.motionY > 0.0D) {
            mc.thePlayer.motionY *= v;
        }
    }

    @Override
    public String getHudSuffix() {
        return this.horizontal.getInt() + "%";
    }
}
