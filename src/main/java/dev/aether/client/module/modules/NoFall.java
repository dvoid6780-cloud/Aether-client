package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;
import net.minecraft.network.play.client.C03PacketPlayer;

public class NoFall extends Module {

    private final Setting distance = Setting.number("Distance", 2.5D, 1.0D, 6.0D, 0.5D);

    public NoFall() {
        super("NoFall", "Prevents fall damage on landing.", Category.PLAYER);
        this.addSettings(this.distance);
    }

    @Override
    public void onTick() {
        if (mc.thePlayer.fallDistance > this.distance.getFloat()) {
            mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer(true));
            mc.thePlayer.fallDistance = 0.0F;
        }
    }
}
