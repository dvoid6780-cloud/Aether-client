package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class TimeChanger extends Module {

    private final Setting time = Setting.number("Time", 1000, 0, 24000, 500);

    public TimeChanger() {
        super("TimeChanger", "Locks the client side world time.", Category.WORLD);
        this.addSettings(this.time);
    }

    @Override
    public void onTick() {
        mc.theWorld.setWorldTime((long) this.time.getNumber());
    }

    @Override
    public String getHudSuffix() {
        return String.valueOf(this.time.getInt());
    }
}
