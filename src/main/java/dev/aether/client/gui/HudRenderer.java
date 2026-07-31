package dev.aether.client.gui;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.ModuleManager;
import dev.aether.client.module.modules.ArrayListModule;
import dev.aether.client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class HudRenderer {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final ModuleManager manager;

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
        this.drawKeystrokes(resolution);
    }

    private void drawArrayList(ScaledResolution resolution) {
        Module arrayListModule = this.manager.getModule("ArrayList");
        if (arrayListModule == null || !arrayListModule.isEnabled()) {
            return;
        }
        ArrayListModule config = (ArrayListModule) arrayListModule;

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

        int y = 2;
        for (Module module : active) {
            // smooth slide-in from the right edge
            module.setAnimation(RenderUtil.approach(module.getAnimation(), 1.0F, 0.25F));

            String text = label(module, config);
            int textWidth = RenderUtil.width(text);
            float slide = (1.0F - module.getAnimation()) * (textWidth + 10);
            float x = resolution.getScaledWidth() - textWidth - 4 + slide;

            RenderUtil.rect(x - 2, y - 1, resolution.getScaledWidth() + slide,
                    y + RenderUtil.fontHeight(), RenderUtil.withAlpha(RenderUtil.BACKGROUND, 110));

            int accent = config.rainbow.getBoolean()
                    ? module.getCategory().getColor().getRGB()
                    : RenderUtil.ACCENT;

            RenderUtil.rect(resolution.getScaledWidth() - 2 + slide, y - 1,
                    resolution.getScaledWidth() + slide, y + RenderUtil.fontHeight(), accent);

            RenderUtil.text(text, x, y, RenderUtil.TEXT);
            y += RenderUtil.fontHeight() + 2;
        }
    }

    private static String label(Module module, ArrayListModule config) {
        String suffix = module.getHudSuffix();
        if (config.showValues.getBoolean() && suffix != null) {
            return module.getName() + " \u00a77" + suffix;
        }
        return module.getName();
    }

    private void drawInfo() {
        int y = 2;
        if (this.manager.isEnabled("FPS")) {
            RenderUtil.text(Minecraft.getDebugFPS() + " fps", 3, y, RenderUtil.ACCENT);
            y += RenderUtil.fontHeight() + 1;
        }
        if (this.manager.isEnabled("Coordinates")) {
            String coords = String.format("%.1f / %.0f / %.1f",
                    this.mc.thePlayer.posX, this.mc.thePlayer.posY, this.mc.thePlayer.posZ);
            RenderUtil.text(coords, 3, y, RenderUtil.TEXT_MUTED);
        }
    }

    private void drawKeystrokes(ScaledResolution resolution) {
        if (!this.manager.isEnabled("Keystrokes")) {
            return;
        }
        int size = 16;
        int gap = 2;
        int left = 4;
        int bottom = resolution.getScaledHeight() - 4;
        int top = bottom - (size * 2 + gap) - (size + gap);

        this.key("W", left + size + gap, top, size, this.mc.gameSettings.keyBindForward.isKeyDown());
        this.key("A", left, top + size + gap, size, this.mc.gameSettings.keyBindLeft.isKeyDown());
        this.key("S", left + size + gap, top + size + gap, size, this.mc.gameSettings.keyBindBack.isKeyDown());
        this.key("D", left + (size + gap) * 2, top + size + gap, size, this.mc.gameSettings.keyBindRight.isKeyDown());
        this.key("", left, top + (size + gap) * 2, size * 3 + gap * 2, this.mc.gameSettings.keyBindJump.isKeyDown());
    }

    private void key(String label, int x, int y, int width, boolean pressed) {
        int height = 16;
        RenderUtil.panel(x, y, x + width, y + height,
                pressed ? RenderUtil.withAlpha(RenderUtil.ACCENT, 60) : RenderUtil.withAlpha(RenderUtil.BACKGROUND, 140),
                pressed ? RenderUtil.ACCENT : RenderUtil.BORDER);

        String text = label.isEmpty() ? "____" : label;
        RenderUtil.text(text, x + (width - RenderUtil.width(text)) / 2F,
                y + (height - RenderUtil.fontHeight()) / 2F + 1,
                pressed ? RenderUtil.ACCENT : RenderUtil.TEXT_MUTED);
    }
}
