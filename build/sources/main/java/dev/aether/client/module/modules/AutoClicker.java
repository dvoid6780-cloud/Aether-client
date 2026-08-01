package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Mouse;

import java.util.Random;

public class AutoClicker extends Module {

    private final Setting minCps = Setting.number("Min CPS", 9, 1, 20, 1);
    private final Setting maxCps = Setting.number("Max CPS", 14, 1, 20, 1);
    private final Setting onlyWeapons = Setting.bool("Hold Left Only", true);

    private final Random random = new Random();
    private long nextClick;

    public AutoClicker() {
        super("AutoClicker", "Clicks at a randomised human-like rate.", Category.COMBAT);
        this.addSettings(this.minCps, this.maxCps, this.onlyWeapons);
    }

    @Override
    public void onTick() {
        if (mc.currentScreen != null) {
            return;
        }
        if (this.onlyWeapons.getBoolean() && !Mouse.isButtonDown(0)) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now < this.nextClick) {
            return;
        }
        double min = Math.min(this.minCps.getNumber(), this.maxCps.getNumber());
        double max = Math.max(this.minCps.getNumber(), this.maxCps.getNumber());
        double cps = min + this.random.nextDouble() * (max - min);
        this.nextClick = now + (long) (1000.0D / Math.max(1.0D, cps));

        KeyBinding.onTick(mc.gameSettings.keyBindAttack.getKeyCode());
    }

    @Override
    public String getHudSuffix() {
        return this.minCps.getInt() + "-" + this.maxCps.getInt();
    }
}
