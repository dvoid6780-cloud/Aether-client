package dev.aether.client.gui;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.ModuleManager;
import dev.aether.client.module.Setting;
import dev.aether.client.util.RenderUtil;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Minimal ClickGUI.
 *
 *  left click  - toggle a module / flip a boolean / cycle a mode
 *  right click - expand or collapse a module's settings
 *  drag        - move a slider
 */
public class ClickGui extends GuiScreen {

    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 190;
    private static final int NAV_WIDTH = 74;
    private static final int ROW_HEIGHT = 15;

    private final ModuleManager manager;
    private final Set<Module> expanded = new HashSet<Module>();

    private Category selected = Category.COMBAT;
    private Setting draggingSlider;
    private float openAnimation;
    private int scroll;

    public ClickGui(ModuleManager manager) {
        this.manager = manager;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.openAnimation = RenderUtil.approach(this.openAnimation, 1.0F, 0.25F);

        ScaledResolution resolution = new ScaledResolution(this.mc);
        int left = (resolution.getScaledWidth() - PANEL_WIDTH) / 2;
        int top = (resolution.getScaledHeight() - PANEL_HEIGHT) / 2
                + (int) ((1.0F - this.openAnimation) * 12);
        int right = left + PANEL_WIDTH;
        int bottom = top + PANEL_HEIGHT;

        RenderUtil.rect(0, 0, resolution.getScaledWidth(), resolution.getScaledHeight(),
                RenderUtil.withAlpha(0x000000, (int) (120 * this.openAnimation)));

        RenderUtil.panel(left, top, right, bottom, RenderUtil.SURFACE, RenderUtil.BORDER);

        // header
        RenderUtil.rect(left, top, right, top + 16, RenderUtil.BACKGROUND);
        RenderUtil.rect(left, top + 15, right, top + 16, RenderUtil.BORDER);
        RenderUtil.rect(left + 6, top + 6, left + 10, top + 10, RenderUtil.ACCENT);
        RenderUtil.text("AETHER", left + 14, top + 4, RenderUtil.TEXT);
        RenderUtil.text("1.8.9", left + 14 + RenderUtil.width("AETHER") + 5, top + 4, RenderUtil.TEXT_MUTED);

        int enabled = 0;
        for (Module module : this.manager.getModules()) {
            if (module.isEnabled()) {
                enabled++;
            }
        }
        String counter = enabled + "/" + this.manager.getModules().size();
        RenderUtil.text(counter, right - RenderUtil.width(counter) - 6, top + 4, RenderUtil.TEXT_MUTED);

        this.drawCategories(left, top + 16, bottom, mouseX, mouseY);
        RenderUtil.rect(left + NAV_WIDTH, top + 16, left + NAV_WIDTH + 1, bottom, RenderUtil.BORDER);
        this.drawModules(left + NAV_WIDTH + 1, top + 16, right, bottom, mouseX, mouseY);

        RenderUtil.text("RSHIFT close", left + 6, bottom + 4, RenderUtil.TEXT_MUTED);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawCategories(int left, int top, int bottom, int mouseX, int mouseY) {
        int y = top + 4;
        for (Category category : Category.values()) {
            boolean hovered = mouseX >= left && mouseX <= left + NAV_WIDTH
                    && mouseY >= y && mouseY <= y + ROW_HEIGHT;
            boolean active = category == this.selected;

            if (active || hovered) {
                RenderUtil.rect(left + 3, y, left + NAV_WIDTH - 3, y + ROW_HEIGHT,
                        RenderUtil.withAlpha(RenderUtil.SURFACE_RAISED, active ? 255 : 150));
            }
            RenderUtil.rect(left + 5, y + 3, left + 6, y + ROW_HEIGHT - 3,
                    RenderUtil.withAlpha(category.getColor().getRGB(), active ? 255 : 110));
            RenderUtil.text(category.getDisplayName(), left + 11, y + 4,
                    active ? RenderUtil.TEXT : RenderUtil.TEXT_MUTED);

            y += ROW_HEIGHT + 1;
        }
    }

    private void drawModules(int left, int top, int right, int bottom, int mouseX, int mouseY) {
        int y = top + 4 - this.scroll;

        for (Module module : this.manager.getModules(this.selected)) {
            module.setAnimation(RenderUtil.approach(module.getAnimation(),
                    module.isEnabled() ? 1.0F : 0.0F, 0.2F));

            boolean hovered = mouseY >= y && mouseY <= y + ROW_HEIGHT && mouseX >= left && mouseX <= right;

            if (y > top && y < bottom - ROW_HEIGHT) {
                if (hovered) {
                    RenderUtil.rect(left + 4, y, right - 4, y + ROW_HEIGHT,
                            RenderUtil.withAlpha(RenderUtil.SURFACE_RAISED, 130));
                }

                // toggle pill
                int pillLeft = left + 8;
                int pillTop = y + 4;
                RenderUtil.panel(pillLeft, pillTop, pillLeft + 14, pillTop + 7,
                        RenderUtil.withAlpha(RenderUtil.ACCENT, (int) (70 * module.getAnimation())),
                        module.isEnabled() ? RenderUtil.ACCENT : RenderUtil.BORDER);
                float knob = pillLeft + 1 + module.getAnimation() * 7;
                RenderUtil.rect(knob, pillTop + 1, knob + 5, pillTop + 6,
                        module.isEnabled() ? RenderUtil.ACCENT : RenderUtil.TEXT_MUTED);

                RenderUtil.text(module.getName(), pillLeft + 20, y + 4,
                        module.isEnabled() ? RenderUtil.ACCENT : RenderUtil.TEXT);

                if (module.getKeyCode() != 0) {
                    String key = "[" + Keyboard.getKeyName(module.getKeyCode()) + "]";
                    RenderUtil.text(key, right - RenderUtil.width(key) - 8, y + 4, RenderUtil.TEXT_MUTED);
                }
            }
            y += ROW_HEIGHT + 1;

            if (!this.expanded.contains(module)) {
                continue;
            }

            for (Setting setting : module.getSettings()) {
                if (y > top && y < bottom - ROW_HEIGHT) {
                    this.drawSetting(setting, left, right, y, mouseX, mouseY);
                }
                y += ROW_HEIGHT;
            }
            y += 2;
        }
    }

    private void drawSetting(Setting setting, int left, int right, int y, int mouseX, int mouseY) {
        int textLeft = left + 22;
        RenderUtil.rect(left + 14, y, left + 15, y + ROW_HEIGHT, RenderUtil.BORDER);

        if (setting.getType() == Setting.Type.BOOLEAN) {
            RenderUtil.text(setting.getName(), textLeft, y + 3, RenderUtil.TEXT_MUTED);
            int boxLeft = right - 16;
            RenderUtil.panel(boxLeft, y + 3, boxLeft + 7, y + 10,
                    setting.getBoolean() ? RenderUtil.ACCENT : 0x00000000,
                    setting.getBoolean() ? RenderUtil.ACCENT : RenderUtil.BORDER);

        } else if (setting.getType() == Setting.Type.NUMBER) {
            String value = String.format("%.1f", setting.getNumber());
            RenderUtil.text(setting.getName(), textLeft, y + 1, RenderUtil.TEXT_MUTED);
            RenderUtil.text(value, right - RenderUtil.width(value) - 8, y + 1, RenderUtil.ACCENT);

            int barLeft = textLeft;
            int barRight = right - 8;
            int barY = y + 11;
            RenderUtil.rect(barLeft, barY, barRight, barY + 2, RenderUtil.BORDER);

            double progress = (setting.getNumber() - setting.getMin())
                    / (setting.getMax() - setting.getMin());
            RenderUtil.rect(barLeft, barY, barLeft + (float) ((barRight - barLeft) * progress),
                    barY + 2, RenderUtil.ACCENT);

            if (this.draggingSlider == setting) {
                double ratio = (mouseX - barLeft) / (double) (barRight - barLeft);
                ratio = Math.max(0.0D, Math.min(1.0D, ratio));
                setting.setNumber(setting.getMin() + ratio * (setting.getMax() - setting.getMin()));
            }

        } else {
            RenderUtil.text(setting.getName(), textLeft, y + 3, RenderUtil.TEXT_MUTED);
            String value = setting.getMode();
            RenderUtil.text(value, right - RenderUtil.width(value) - 8, y + 3, RenderUtil.ACCENT);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        super.mouseClicked(mouseX, mouseY, button);

        ScaledResolution resolution = new ScaledResolution(this.mc);
        int left = (resolution.getScaledWidth() - PANEL_WIDTH) / 2;
        int top = (resolution.getScaledHeight() - PANEL_HEIGHT) / 2;
        int right = left + PANEL_WIDTH;
        int bottom = top + PANEL_HEIGHT;

        // categories
        int y = top + 20;
        for (Category category : Category.values()) {
            if (mouseX >= left && mouseX <= left + NAV_WIDTH && mouseY >= y && mouseY <= y + ROW_HEIGHT) {
                this.selected = category;
                this.scroll = 0;
                return;
            }
            y += ROW_HEIGHT + 1;
        }

        // modules + settings
        int moduleLeft = left + NAV_WIDTH + 1;
        y = top + 20 - this.scroll;

        List<Module> modules = this.manager.getModules(this.selected);
        for (Module module : modules) {
            if (mouseX >= moduleLeft && mouseX <= right && mouseY >= y && mouseY <= y + ROW_HEIGHT) {
                if (button == 0) {
                    module.toggle();
                } else if (button == 1 && !module.getSettings().isEmpty()) {
                    if (!this.expanded.remove(module)) {
                        this.expanded.add(module);
                    }
                }
                return;
            }
            y += ROW_HEIGHT + 1;

            if (!this.expanded.contains(module)) {
                continue;
            }
            for (Setting setting : module.getSettings()) {
                if (mouseX >= moduleLeft && mouseX <= right && mouseY >= y && mouseY <= y + ROW_HEIGHT) {
                    if (setting.getType() == Setting.Type.BOOLEAN && button == 0) {
                        setting.toggle();
                    } else if (setting.getType() == Setting.Type.MODE && button == 0) {
                        setting.cycleMode();
                    } else if (setting.getType() == Setting.Type.NUMBER) {
                        this.draggingSlider = setting;
                    }
                    return;
                }
                y += ROW_HEIGHT;
            }
            y += 2;
        }

        if (mouseY > bottom || mouseY < top) {
            this.mc.displayGuiScreen(null);
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        this.draggingSlider = null;
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = org.lwjgl.input.Mouse.getEventDWheel();
        if (wheel != 0) {
            this.scroll = Math.max(0, this.scroll - Integer.signum(wheel) * 12);
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RSHIFT) {
            this.mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
