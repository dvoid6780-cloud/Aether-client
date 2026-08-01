package dev.aether.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

import java.awt.Color;

/** Tiny drawing helpers shared by the HUD and the ClickGUI. */
public class RenderUtil extends Gui {

    public static final int TEXT = new Color(236, 240, 244).getRGB();
    public static final int TEXT_MUTED = new Color(148, 156, 166).getRGB();

    public static int alphaOf(int base) {
        return (int) Theme.INSTANCE.transparency.getNumber() * base / 255;
    }

    public static int background() {
        return new Color(14, 16, 19, alphaOf(235)).getRGB();
    }

    public static int surface() {
        return new Color(22, 25, 29, alphaOf(235)).getRGB();
    }

    public static int surfaceRaised() {
        return new Color(36, 40, 46, alphaOf(240)).getRGB();
    }

    public static int border() {
        return new Color(255, 255, 255, alphaOf(30)).getRGB();
    }

    public static int accent() {
        return Theme.INSTANCE.accentColor();
    }

    public static int hudBackground() {
        return new Color(14, 16, 19, (int) Theme.INSTANCE.hudTransparency.getNumber()).getRGB();
    }

    public static void rect(float left, float top, float right, float bottom, int color) {
        drawRect((int) left, (int) top, (int) right, (int) bottom, color);
    }

    /** Filled rectangle with a 1px border. */
    public static void panel(float left, float top, float right, float bottom, int fill, int borderColor) {
        rect(left, top, right, bottom, fill);
        rect(left, top, right, top + 1, borderColor);
        rect(left, bottom - 1, right, bottom, borderColor);
        rect(left, top, left + 1, bottom, borderColor);
        rect(right - 1, top, right, bottom, borderColor);
    }

    public static void text(String value, float x, float y, int color) {
        if (Theme.INSTANCE.textShadow.getBoolean()) {
            Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(value, x, y, color);
        } else {
            Minecraft.getMinecraft().fontRendererObj.drawString(value, (int) x, (int) y, color);
        }
    }

    public static int width(String value) {
        return Minecraft.getMinecraft().fontRendererObj.getStringWidth(value);
    }

    public static int fontHeight() {
        return Minecraft.getMinecraft().fontRendererObj.FONT_HEIGHT;
    }

    public static int withAlpha(int rgb, int alpha) {
        Color color = new Color(rgb, true);
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                Math.max(0, Math.min(255, alpha))).getRGB();
    }

    /** Frame-rate independent easing towards a target value. */
    public static float approach(float current, float target, float speed) {
        if (!Theme.INSTANCE.animations.getBoolean()) {
            return target;
        }
        if (Math.abs(target - current) < 0.001F) {
            return target;
        }
        return current + (target - current) * speed;
    }

    public static float ease(float current, float target) {
        return approach(current, target, Theme.INSTANCE.speed());
    }
}
