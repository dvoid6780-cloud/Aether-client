package dev.aether.client.gui;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.ModuleManager;
import dev.aether.client.module.modules.ArrayListModule;
import dev.aether.client.module.modules.Clock;
import dev.aether.client.module.modules.CpsDisplay;
import dev.aether.client.module.modules.KeystrokesModule;
import dev.aether.client.module.modules.Watermark;
import dev.aether.client.util.ClickTracker;
import dev.aether.client.util.HudElement;
import dev.aether.client.util.HudLayout;
import dev.aether.client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

public class HudRenderer {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final ModuleManager manager;
    private final SimpleDateFormat withSeconds = new SimpleDateFormat("HH:mm:ss");
    private final SimpleDateFormat withoutSeconds = new SimpleDateFormat("HH:mm");

    public HudRenderer(ModuleManager manager) {
        this.manager = manager;
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || this.mc.thePlayer == null) {
            return;
        }
        ScaledResolution resolution = new ScaledResolution(this.mc);

        this.drawArrayList(resolution);
        this.drawInfo();
        this.drawKeystrokes();
        this.drawCps();
        this.drawWatermark();
        this.drawClock();
    }

    private void drawArrayList(ScaledResolution resolution) {
        Module arrayListModule = this.manager.getModule("ArrayList");
        if (arrayListModule == null || !arrayListModule.isEnabled()) {
            return;
        }
        final ArrayListModule config = (ArrayListModule) arrayListModule;

        List<Module> active = new ArrayList<Module>();
        for (Module module : this.manager.getModules()) {
            if (module.isEnabled() && module.getCategory() != Category.HUD) {
                active.add(module);
            }
        }

        if (config.sort.isMode("Alphabetical")) {
            Collections.sort(active, new Comparator<Module>() {
                public int compare(Module a, Module b) {
                    return a.getName().compareToIgnoreCase(b.getName());
                }
            });
        } else {
            Collections.sort(active, new Comparator<Module>() {
                public int compare(Module a, Module b) {
                    return RenderUtil.width(label(b, config)) - RenderUtil.width(label(a, config));
                }
            });
        }

        HudElement element = HudLayout.INSTANCE.arrayList;
        int anchorRight = element.getX() <= 0
                ? resolution.getScaledWidth() : element.getX() + element.getWidth();
        int y = element.getY();
        int widest = 40;

        for (Module module : active) {
            module.setAnimation(RenderUtil.approach(module.getAnimation(), 1.0F, 0.25F));

            String text = label(module, config);
            int textWidth = RenderUtil.width(text);
            widest = Math.max(widest, textWidth + 6);
            float slide = (1.0F - module.getAnimation()) * (textWidth + 10);
            float x = anchorRight - textWidth - 4 + slide;

            if (config.background.getBoolean()) {
                RenderUtil.rect(x - 2, y - 1, anchorRight + slide,
                        y + RenderUtil.fontHeight(), RenderUtil.hudBackground());
            }
            int accent = config.rainbow.getBoolean()
                    ? module.getCategory().getColor().getRGB() : RenderUtil.accent();
            if (config.sideBar.getBoolean()) {
                RenderUtil.rect(anchorRight - 2 + slide, y - 1, anchorRight + slide,
                        y + RenderUtil.fontHeight(), accent);
            }
            RenderUtil.text(text, x, y, RenderUtil.TEXT);
            y += RenderUtil.fontHeight() + 2;
        }
        element.setSize(widest, Math.max(10, y - element.getY()));
    }

    private static String label(Module module, ArrayListModule config) {
        String suffix = module.getHudSuffix();
        if (config.showValues.getBoolean() && suffix != null) {
            return module.getName() + " \u00a77" + suffix;
        }
        return module.getName();
    }

    private void drawInfo() {
        HudElement element = HudLayout.INSTANCE.info;
        int y = element.getY();
        int width = 40;
        if (this.manager.isEnabled("FPS")) {
            String fps = Minecraft.getDebugFPS() + " fps";
            RenderUtil.text(fps, element.getX(), y, RenderUtil.accent());
            width = Math.max(width, RenderUtil.width(fps));
            y += RenderUtil.fontHeight() + 1;
        }
        if (this.manager.isEnabled("Coordinates")) {
            String coords = String.format("%.1f / %.0f / %.1f",
                    this.mc.thePlayer.posX, this.mc.thePlayer.posY, this.mc.thePlayer.posZ);
            RenderUtil.text(coords, element.getX(), y, RenderUtil.TEXT_MUTED);
            width = Math.max(width, RenderUtil.width(coords));
            y += RenderUtil.fontHeight() + 1;
        }
        element.setSize(width, Math.max(10, y - element.getY()));
    }

    private void drawCps() {
        if (!this.manager.isEnabled("CPS")) {
            return;
        }
        CpsDisplay config = (CpsDisplay) this.manager.getModule("CPS");
        HudElement element = HudLayout.INSTANCE.cps;
        String text = ClickTracker.left() + " cps";
        if (config.rightClicks.getBoolean()) {
            text = text + " \u00a77| " + ClickTracker.right();
        }
        RenderUtil.text(text, element.getX(), element.getY(), RenderUtil.accent());
        element.setSize(RenderUtil.width(text), RenderUtil.fontHeight());
    }

    private void drawWatermark() {
        if (!this.manager.isEnabled("Watermark")) {
            return;
        }
        Watermark config = (Watermark) this.manager.getModule("Watermark");
        HudElement element = HudLayout.INSTANCE.watermark;
        String text = config.style.isMode("Full") ? "Aether \u00a77| 1.8.9" : "Aether";
        RenderUtil.text(text, element.getX(), element.getY(), RenderUtil.accent());
        element.setSize(RenderUtil.width(text), RenderUtil.fontHeight());
    }

    private void drawClock() {
        if (!this.manager.isEnabled("Clock")) {
            return;
        }
        Clock config = (Clock) this.manager.getModule("Clock");
        HudElement element = HudLayout.INSTANCE.clock;
        String text = (config.seconds.getBoolean() ? this.withSeconds : this.withoutSeconds)
                .format(new Date());
        RenderUtil.text(text, element.getX(), element.getY(), RenderUtil.TEXT_MUTED);
        element.setSize(RenderUtil.width(text), RenderUtil.fontHeight());
    }

    private void drawKeystrokes() {
        if (!this.manager.isEnabled("Keystrokes")) {
            return;
        }
        KeystrokesModule config = (KeystrokesModule) this.manager.getModule("Keystrokes");
        HudElement element = HudLayout.INSTANCE.keystrokes;

        int size = 16;
        int gap = 2;
        int left = element.getX();
        int top = element.getY();

        this.key("W", left + size + gap, top, size, this.mc.gameSettings.keyBindForward.isKeyDown());
        this.key("A", left, top + size + gap, size, this.mc.gameSettings.keyBindLeft.isKeyDown());
        this.key("S", left + size + gap, top + size + gap, size, this.mc.gameSettings.keyBindBack.isKeyDown());
        this.key("D", left + (size + gap) * 2, top + size + gap, size, this.mc.gameSettings.keyBindRight.isKeyDown());

        int y = top + (size + gap) * 2;
        if (config.showMouse.getBoolean()) {
            this.key("LMB", left, y, size + gap + size / 2, Mouse.isButtonDown(0));
            this.key("RMB", left + size + gap + size / 2 + gap, y,
                    size + gap + size / 2, Mouse.isButtonDown(1));
            y += size + gap;
        }
        if (config.showSpace.getBoolean()) {
            this.key("", left, y, size * 3 + gap * 2, this.mc.gameSettings.keyBindJump.isKeyDown());
            y += size + gap;
        }
        element.setSize(size * 3 + gap * 2, y - top);
    }

    private void key(String label, int x, int y, int width, boolean pressed) {
        int height = 16;
        RenderUtil.panel(x, y, x + width, y + height,
                pressed ? RenderUtil.withAlpha(RenderUtil.accent(), 60) : RenderUtil.hudBackground(),
                pressed ? RenderUtil.accent() : RenderUtil.border());

        String text = label.isEmpty() ? "____" : label;
        RenderUtil.text(text, x + (width - RenderUtil.width(text)) / 2F,
                y + (height - RenderUtil.fontHeight()) / 2F + 1,
                pressed ? RenderUtil.accent() : RenderUtil.TEXT_MUTED);
    }
}
