package dev.aether.client.gui;

import dev.aether.client.module.ModuleManager;
import dev.aether.client.util.Config;
import dev.aether.client.util.HudElement;
import dev.aether.client.util.HudLayout;
import dev.aether.client.util.RenderUtil;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;

import java.io.IOException;

/** Drag every HUD component wherever you want it. */
public class HudEditor extends GuiScreen {

    private final ModuleManager manager;
    private final GuiScreen parent;

    private HudElement dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudEditor(ModuleManager manager, GuiScreen parent) {
        this.manager = manager;
        this.parent = parent;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        ScaledResolution resolution = new ScaledResolution(this.mc);
        RenderUtil.rect(0, 0, resolution.getScaledWidth(), resolution.getScaledHeight(),
                RenderUtil.withAlpha(0x000000, 140));

        if (this.dragging != null) {
            this.dragging.setPosition(mouseX - this.dragOffsetX, mouseY - this.dragOffsetY);
        }

        for (HudElement element : HudLayout.INSTANCE.getElements()) {
            boolean on = this.manager.isEnabled(element.getModuleName());
            boolean hovered = element.contains(mouseX, mouseY);

            RenderUtil.panel(element.getX() - 2, element.getY() - 2,
                    element.getX() + element.getWidth() + 2,
                    element.getY() + element.getHeight() + 2,
                    RenderUtil.withAlpha(RenderUtil.surface(), hovered ? 180 : 90),
                    hovered ? RenderUtil.accent() : RenderUtil.border());
            RenderUtil.text(element.getName(), element.getX(), element.getY(),
                    on ? RenderUtil.accent() : RenderUtil.TEXT_MUTED);
        }

        String title = "HUD EDITOR";
        RenderUtil.text(title, (resolution.getScaledWidth() - RenderUtil.width(title)) / 2, 8, RenderUtil.accent());
        String hint = "drag components  -  right click toggles them  -  ESC to go back";
        RenderUtil.text(hint, (resolution.getScaledWidth() - RenderUtil.width(hint)) / 2, 20, RenderUtil.TEXT_MUTED);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        super.mouseClicked(mouseX, mouseY, button);
        for (HudElement element : HudLayout.INSTANCE.getElements()) {
            if (!element.contains(mouseX, mouseY)) {
                continue;
            }
            if (button == 1) {
                if (this.manager.getModule(element.getModuleName()) != null) {
                    this.manager.getModule(element.getModuleName()).toggle();
                }
            } else {
                this.dragging = element;
                this.dragOffsetX = mouseX - element.getX();
                this.dragOffsetY = mouseY - element.getY();
            }
            return;
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        this.dragging = null;
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            Config.save(this.manager);
            this.mc.displayGuiScreen(this.parent);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
