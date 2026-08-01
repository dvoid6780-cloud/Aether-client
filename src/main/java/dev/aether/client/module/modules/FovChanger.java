package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class FovChanger extends Module {

    private final Setting fov = Setting.number("FOV", 110, 30, 140, 1);
    private float previous = 90.0F;

    public FovChanger() {
        super("FovChanger", "Locks your field of view to a custom value.", Category.RENDER);
        this.addSettings(this.fov);
    }

    @Override
    public void onEnable() {
        this.previous = mc.gameSettings.fovSetting;
    }

    @Override
    public void onTick() {
        mc.gameSettings.fovSetting = this.fov.getFloat();
    }

    @Override
    public void onDisable() {
        mc.gameSettings.fovSetting = this.previous;
    }

    @Override
    public String getHudSuffix() {
        return String.valueOf(this.fov.getInt());
    }
}
