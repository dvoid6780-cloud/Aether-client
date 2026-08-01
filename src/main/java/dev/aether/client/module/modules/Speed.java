package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;
import net.minecraft.util.MathHelper;

public class Speed extends Module {

    private final Setting mode = Setting.mode("Mode", "Strafe", "Strafe", "BHop", "Vanilla");
    private final Setting boost = Setting.number("Boost", 1.4D, 1.0D, 3.0D, 0.05D);

    public Speed() {
        super("Speed", "Moves you faster than vanilla allows.", Category.MOVEMENT);
        this.addSettings(this.mode, this.boost);
    }

    @Override
    public void onTick() {
        float forward = mc.thePlayer.moveForward;
        float strafe = mc.thePlayer.moveStrafing;
        if (forward == 0.0F && strafe == 0.0F) {
            return;
        }
        if (this.mode.isMode("BHop") && mc.thePlayer.onGround) {
            mc.thePlayer.jump();
        }
        if (this.mode.isMode("Vanilla")) {
            mc.thePlayer.motionX *= this.boost.getNumber();
            mc.thePlayer.motionZ *= this.boost.getNumber();
            return;
        }

        float yaw = mc.thePlayer.rotationYaw * 0.017453292F;
        double speed = 0.2873D * this.boost.getNumber();
        mc.thePlayer.motionX = forward * speed * (-MathHelper.sin(yaw)) + strafe * speed * MathHelper.cos(yaw);
        mc.thePlayer.motionZ = forward * speed * MathHelper.cos(yaw) + strafe * speed * MathHelper.sin(yaw);
    }

    @Override
    public String getHudSuffix() {
        return this.mode.getMode();
    }
}
