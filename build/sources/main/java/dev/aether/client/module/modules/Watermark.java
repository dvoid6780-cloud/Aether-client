package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class Watermark extends Module {

    public final Setting style = Setting.mode("Style", "Minimal", "Minimal", "Full");

    public Watermark() {
        super("Watermark", "Small Aether logo on screen.", Category.HUD);
        this.addSettings(this.style);
    }
}
