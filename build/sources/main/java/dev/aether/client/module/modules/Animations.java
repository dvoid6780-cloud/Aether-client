package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

/**
 * Custom swing / hand animations.
 *
 * Preset "1.7" restores the old fast, short swing arc, the other presets are
 * progressively smoother. Swing Speed controls how many ticks a full swing takes.
 */
public class Animations extends Module {

    public final Setting preset = Setting.mode("Preset", "1.7", "1.7", "Exhibition", "Swank", "Smooth", "Vanilla");
    public final Setting swingSpeed = Setting.number("Swing Speed", 6, 1, 12, 1);
    public final Setting fastSwing = Setting.bool("Fast Swing", true);
    public final Setting oldBlockHit = Setting.bool("1.7 Block Hit", true);

    public Animations() {
        super("Animations", "1.7 style swing and hand animations.", Category.RENDER);
        this.addSettings(this.preset, this.swingSpeed, this.fastSwing, this.oldBlockHit);
    }

    /** Ticks a full swing should take for the current preset. */
    public int swingDuration() {
        int base = this.swingSpeed.getInt();
        if (this.preset.isMode("1.7")) {
            return Math.max(1, base - 2);
        }
        if (this.preset.isMode("Exhibition")) {
            return Math.max(1, base - 1);
        }
        if (this.preset.isMode("Swank")) {
            return base;
        }
        if (this.preset.isMode("Smooth")) {
            return base + 2;
        }
        return 6;
    }

    @Override
    public void onTick() {
        if (mc.thePlayer == null) {
            return;
        }
        int duration = this.swingDuration();

        if (mc.thePlayer.isSwingInProgress) {
            // speed the swing up / slow it down by nudging the progress counter
            if (this.fastSwing.getBoolean() && duration < 6) {
                mc.thePlayer.swingProgressInt += (6 - duration);
            }
            if (duration > 6 && mc.thePlayer.swingProgressInt > 0) {
                mc.thePlayer.swingProgressInt -= 1;
            }
            if (mc.thePlayer.swingProgressInt >= duration) {
                mc.thePlayer.swingProgressInt = 0;
                mc.thePlayer.isSwingInProgress = false;
            }
        }

        // 1.7 block hitting: keep swinging while the sword is raised
        if (this.oldBlockHit.getBoolean() && mc.thePlayer.isUsingItem()
                && mc.gameSettings.keyBindAttack.isKeyDown() && !mc.thePlayer.isSwingInProgress) {
            mc.thePlayer.swingItem();
        }
    }

    @Override
    public String getHudSuffix() {
        return this.preset.getMode();
    }
}
