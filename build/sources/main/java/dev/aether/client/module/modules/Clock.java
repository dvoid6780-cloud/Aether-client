package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class Clock extends Module {

    public final Setting seconds = Setting.bool("Seconds", true);

    public Clock() {
        super("Clock", "Shows your system time.", Category.HUD);
        this.addSettings(this.seconds);
    }
}
