package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;

public class AutoRespawn extends Module {

    public AutoRespawn() {
        super("AutoRespawn", "Respawns instantly after dying.", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (mc.thePlayer.getHealth() <= 0.0F) {
            mc.thePlayer.respawnPlayer();
        }
    }
}
