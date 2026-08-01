package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

/** Extends the range KillAura is allowed to use. */
public class Reach extends Module {

    public final Setting blocks = Setting.number("Blocks", 3.2D, 3.0D, 6.0D, 0.1D);

    public Reach() {
        super("Reach", "Lets KillAura hit from further away.", Category.COMBAT);
        this.addSettings(this.blocks);
    }

    @Override
    public String getHudSuffix() {
        return String.format("%.1f", this.blocks.getNumber());
    }
}
