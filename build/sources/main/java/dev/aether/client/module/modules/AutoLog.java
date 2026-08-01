package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class AutoLog extends Module {

    private final Setting health = Setting.number("Health", 5, 1, 19, 1);

    public AutoLog() {
        super("AutoLog", "Disconnects when your health gets low.", Category.WORLD);
        this.addSettings(this.health);
    }

    @Override
    public void onTick() {
        if (mc.thePlayer.getHealth() <= this.health.getFloat() && mc.thePlayer.getHealth() > 0.0F) {
            this.setEnabled(false);
            mc.theWorld.sendQuittingDisconnectingPacket();
        }
    }

    @Override
    public String getHudSuffix() {
        return String.valueOf(this.health.getInt());
    }
}
