package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class WeatherChanger extends Module {

    private final Setting mode = Setting.mode("Weather", "Clear", "Clear", "Rain");

    public WeatherChanger() {
        super("WeatherChanger", "Forces clear or rainy weather client side.", Category.WORLD);
        this.addSettings(this.mode);
    }

    @Override
    public void onTick() {
        boolean raining = this.mode.isMode("Rain");
        mc.theWorld.getWorldInfo().setRaining(raining);
        mc.theWorld.setRainStrength(raining ? 1.0F : 0.0F);
    }

    @Override
    public String getHudSuffix() {
        return this.mode.getMode();
    }
}
