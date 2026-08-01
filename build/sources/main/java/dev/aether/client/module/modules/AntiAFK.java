package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

import java.util.Random;

public class AntiAFK extends Module {

    private final Setting rotate = Setting.bool("Rotate", true);
    private final Setting jump = Setting.bool("Jump", true);
    private final Setting delay = Setting.number("Delay", 5, 1, 30, 1);

    private final Random random = new Random();
    private long last;

    public AntiAFK() {
        super("AntiAFK", "Small random movements so you are never kicked.", Category.PLAYER);
        this.addSettings(this.rotate, this.jump, this.delay);
    }

    @Override
    public void onTick() {
        long now = System.currentTimeMillis();
        if (now - this.last < (long) this.delay.getNumber() * 1000L) {
            return;
        }
        this.last = now;
        if (this.rotate.getBoolean()) {
            mc.thePlayer.rotationYaw += this.random.nextInt(60) - 30;
        }
        if (this.jump.getBoolean() && mc.thePlayer.onGround) {
            mc.thePlayer.jump();
        }
    }
}
