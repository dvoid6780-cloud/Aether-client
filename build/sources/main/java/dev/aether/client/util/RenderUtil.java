package dev.aether.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

import java.awt.Color;

/** Tiny drawing helpers shared by the HUD and the ClickGUI. */
public class RenderUtil extends Gui {

    public static final int BACKGROUND = new Color(18, 20, 24, 220).getRGB();
    public static final int SURFACE = new Color(28, 31, 36, 235).getRGB();
    public static final int SURFACE_RAISED = new Color(38, 42, 48, 235).getRGB();
    public static final int BORDER = new Color(255, 255, 255, 26).getRGB();
    public static final int TEXT = new Color(236, 240, 244).getRGB();
    public static final int TEXT_MUTED = new Color(148, 156, 166).getRGB();
    public static final int ACCENT = new Color(93, 226, 168).getRGB();

    public static void rect(float left, float top, float right, float bottom, int color) {
        drawRect((int) left, (int) top, (int) right, (int) bottom, color);
    }

    /** Filled rectangle with a 1px border. */
    public static void panel(float left, float top, float right, float bottom, int fill, int border) {
        rect(left, top, right, bottom, fill);
        rect(left, top, right, top + 1, border);
        rect(left, bottom - 1, right, bottom, border);
        rect(left, top, left + 1, bottom, border);
        rect(right - 1, top, right, bottom, border);
    }

    public static void text(String value, float x, float y, int color) {
        Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(value, x, y, color);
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
        float delta = (target - current) * speed;
        if (Math.abs(target - current) < 0.001F) {
            return target;
        }
        return current + delta;
    }
}
