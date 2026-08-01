package dev.aether.client.util;

import dev.aether.client.module.Setting;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/** Global look & feel settings, edited from the ClickGUI "Settings" tab. */
public class Theme {

    public static final Theme INSTANCE = new Theme();

    public final Setting accent = Setting.mode("Accent", "Mint",
            "Mint", "Sky", "Violet", "Rose", "Amber", "White", "Rainbow");
    public final Setting transparency = Setting.number("Transparency", 220, 40, 255);
    public final Setting hudTransparency = Setting.number("HUD Opacity", 110, 0, 255);
    public final Setting textShadow = Setting.bool("Text Shadow", true);
    public final Setting animations = Setting.bool("GUI Animations", true);
    public final Setting animSpeed = Setting.number("Anim Speed", 25, 5, 60);
    public final Setting categoryColors = Setting.bool("Category Colors", true);
    public final Setting darkenBackground = Setting.bool("Darken Background", true);

    private final List<Setting> settings = new ArrayList<Setting>();

    private Theme() {
        this.settings.add(this.accent);
        this.settings.add(this.transparency);
        this.settings.add(this.hudTransparency);
        this.settings.add(this.textShadow);
        this.settings.add(this.animations);
        this.settings.add(this.animSpeed);
        this.settings.add(this.categoryColors);
        this.settings.add(this.darkenBackground);
    }

    public List<Setting> getSettings() {
        return this.settings;
    }

    public float speed() {
        return this.animations.getBoolean() ? (float) (this.animSpeed.getNumber() / 100.0D) : 1.0F;
    }

    public int accentColor() {
        String mode = this.accent.getMode();
        if (mode.equals("Sky")) return new Color(0x4CC2E2).getRGB();
        if (mode.equals("Violet")) return new Color(0xB07CE2).getRGB();
        if (mode.equals("Rose")) return new Color(0xE2574C).getRGB();
        if (mode.equals("Amber")) return new Color(0xE2A94C).getRGB();
        if (mode.equals("White")) return new Color(0xECF0F4).getRGB();
        if (mode.equals("Rainbow")) {
            float hue = (System.currentTimeMillis() % 4000L) / 4000.0F;
            return Color.HSBtoRGB(hue, 0.55F, 1.0F);
        }
        return new Color(0x5DE2A8).getRGB();
    }
}
