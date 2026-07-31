package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import net.minecraft.network.play.client.C03PacketPlayer;

public class NoFall extends Module {

    public NoFall() {
        super("NoFall", "Prevents fall damage on landing.", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (mc.thePlayer.fallDistance > 2.5F) {
            mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer(true));
            mc.thePlayer.fallDistance = 0.0F;
        }
    }
}
