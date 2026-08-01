package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class Zoom extends Module {

    private final Setting amount = Setting.number("FOV", 25, 5, 70, 1);
    private final Setting slowMouse = Setting.bool("Slow Mouse", true);

    private float previousFov = 90.0F;
    private float previousSensitivity = 0.5F;

    public Zoom() {
        super("Zoom", "Toggleable optifine style zoom.", Category.RENDER);
        this.addSettings(this.amount, this.slowMouse);
    }

    @Override
    public void onEnable() {
        this.previousFov = mc.gameSettings.fovSetting;
        this.previousSensitivity = mc.gameSettings.mouseSensitivity;
        mc.gameSettings.fovSetting = this.amount.getFloat();
        if (this.slowMouse.getBoolean()) {
            mc.gameSettings.mouseSensitivity = this.previousSensitivity * 0.4F;
        }
    }

    @Override
    public void onDisable() {
        mc.gameSettings.fovSetting = this.previousFov;
        mc.gameSettings.mouseSensitivity = this.previousSensitivity;
    }
}
