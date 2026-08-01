package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;

public class NoHurtCam extends Module {

    public NoHurtCam() {
        super("NoHurtCam", "Removes the camera tilt when you take damage.", Category.RENDER);
    }

    @Override
    public void onTick() {
        mc.thePlayer.hurtTime = 0;
    }
}
