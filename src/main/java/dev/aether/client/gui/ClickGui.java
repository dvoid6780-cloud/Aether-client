package dev.aether.client.gui;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.ModuleManager;
import dev.aether.client.module.Setting;
import dev.aether.client.util.Config;
import dev.aether.client.util.RenderUtil;
import dev.aether.client.util.Theme;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * ClickGUI.
 *
 *  left click   - toggle a module / flip a setting / cycle a mode
 *  right click  - expand or collapse a module's settings
 *  middle click - or clicking the [key] chip: rebind the module
 *  drag         - move a slider
 */
public class ClickGui extends GuiScreen {

    private static final int PANEL_WIDTH = 340;
    private static final int PANEL_HEIGHT = 214;
    private static final int NAV_WIDTH = 82;
    private static final int ROW_HEIGHT = 15;

    private final ModuleManager manager;
    private final Set<Module> expanded = new HashSet<Module>();
    private final List<Row> rows = new ArrayList<Row>();

    /** null == the Settings tab. */
    private Category selected = Category.COMBAT;
    private boolean settingsTab;

    private Setting draggingSlider;
    private Module binding;
    private float openAnimation;
    private int scroll;

    private int panelLeft;
    private int panelTop;

    public ClickGui(ModuleManager manager) {
        this.manager = manager;
    }

    private static class Row {
        Module module;
        Setting setting;
        int y;

        Row(Module module, Setting setting, int y) {
            this.module = module;
            this.setting = setting;
            this.y = y;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.openAnimation = RenderUtil.approach(this.openAnimation, 1.0F, 0.25F);

        ScaledResolution resolution = new ScaledResolution(this.mc);
        int left = (resolution.getScaledWidth() - PANEL_WIDTH) / 2;
        int top = (resolution.getScaledHeight() - PANEL_HEIGHT) / 2;
        this.panelLeft = left;
        this.panelTop = top;
        int right = left + PANEL_WIDTH;
        int bottom = top + PANEL_HEIGHT;

        if (Theme.INSTANCE.darkenBackground.getBoolean()) {
            RenderUtil.rect(0, 0, resolution.getScaledWidth(), resolution.getScaledHeight(),
                    RenderUtil.withAlpha(0x000000, (int) (130 * this.openAnimation)));
        }

        RenderUtil.panel(left, top, right, bottom, RenderUtil.surface(), RenderUtil.border());

        // header
        RenderUtil.rect(left, top, right, top + 16, RenderUtil.background());
        RenderUtil.rect(left, top + 15, right, top + 16, RenderUtil.border());
        RenderUtil.rect(left + 6, top + 6, left + 10, top + 10, RenderUtil.accent());
        RenderUtil.text("AETHER", left + 14, top + 4, RenderUtil.TEXT);
        RenderUtil.text("1.8.9", left + 14 + RenderUtil.width("AETHER") + 5, top + 4, RenderUtil.TEXT_MUTED);

        String counter = this.manager.enabledCount() + "/" + this.manager.getModules().size();
        RenderUtil.text(counter, right - RenderUtil.width(counter) - 6, top + 4, RenderUtil.TEXT_MUTED);

        // "Customize HUD" button
        boolean hudHovered = this.inHudButton(mouseX, mouseY);
        RenderUtil.panel(this.hudButtonLeft(), top + 3, right - RenderUtil.width(counter) - 12, top + 13,
                hudHovered ? RenderUtil.withAlpha(RenderUtil.accent(), 60) : 0x00000000,
                hudHovered ? RenderUtil.accent() : RenderUtil.border());
        RenderUtil.text("Customize HUD", this.hudButtonLeft() + 4, top + 4,
                hudHovered ? RenderUtil.accent() : RenderUtil.TEXT_MUTED);

        this.drawNav(left, top + 16, mouseX, mouseY);
        RenderUtil.rect(left + NAV_WIDTH, top + 16, left + NAV_WIDTH + 1, bottom, RenderUtil.border());
        this.drawContent(left + NAV_WIDTH + 1, top + 16, right, bottom, mouseX, mouseY);

        if (this.draggingSlider != null && Mouse.isButtonDown(0)) {
            int barLeft = left + NAV_WIDTH + 1 + 22;
            int barRight = right - 8;
            double progress = (double) (mouseX - barLeft) / (double) (barRight - barLeft);
            progress = Math.max(0.0D, Math.min(1.0D, progress));
            this.draggingSlider.setNumber(this.draggingSlider.getMin()
                    + progress * (this.draggingSlider.getMax() - this.draggingSlider.getMin()));
        }

        String hint = this.binding != null
                ? "press a key to bind " + this.binding.getName() + " (DELETE = none)"
                : "left toggle  -  right settings  -  middle / [key] rebind";
        RenderUtil.text(hint, left + 6, bottom + 4,
                this.binding != null ? RenderUtil.accent() : RenderUtil.TEXT_MUTED);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private int hudButtonLeft() {
        return this.panelLeft + PANEL_WIDTH - 150;
    }

    private boolean inHudButton(int mouseX, int mouseY) {
        return mouseX >= this.hudButtonLeft() && mouseX <= this.hudButtonLeft() + 66
                && mouseY >= this.panelTop + 3 && mouseY <= this.panelTop + 13;
    }

    private void drawNav(int left, int top, int mouseX, int mouseY) {
        int y = top + 4;
        for (Category category : Category.values()) {
            boolean hovered = mouseX >= left && mouseX <= left + NAV_WIDTH
                    && mouseY >= y && mouseY <= y + ROW_HEIGHT;
            boolean active = !this.settingsTab && category == this.selected;
            this.navRow(left, y, category.getDisplayName(),
                    Theme.INSTANCE.categoryColors.getBoolean()
                            ? category.getColor().getRGB() : RenderUtil.accent(),
                    active, hovered);
            y += ROW_HEIGHT + 1;
        }
        y += 4;
        boolean hovered = mouseX >= left && mouseX <= left + NAV_WIDTH
                && mouseY >= y && mouseY <= y + ROW_HEIGHT;
        this.navRow(left, y, "Settings", RenderUtil.accent(), this.settingsTab, hovered);
    }

    private void navRow(int left, int y, String label, int color, boolean active, boolean hovered) {
        if (active || hovered) {
            RenderUtil.rect(left + 3, y, left + NAV_WIDTH - 3, y + ROW_HEIGHT,
                    RenderUtil.withAlpha(RenderUtil.surfaceRaised(), active ? 255 : 150));
        }
        RenderUtil.rect(left + 5, y + 3, left + 6, y + ROW_HEIGHT - 3,
                RenderUtil.withAlpha(color, active ? 255 : 110));
        RenderUtil.text(label, left + 11, y + 4, active ? RenderUtil.TEXT : RenderUtil.TEXT_MUTED);
    }

    private int settingsNavY() {
        return this.panelTop + 16 + 4 + (Category.values().length) * (ROW_HEIGHT + 1) + 4;
    }

    private void drawContent(int left, int top, int right, int bottom, int mouseX, int mouseY) {
        this.rows.clear();
        int y = top + 4 - this.scroll;

        if (this.settingsTab) {
            for (Setting setting : Theme.INSTANCE.getSettings()) {
                this.rows.add(new Row(null, setting, y));
                if (y > top && y < bottom - ROW_HEIGHT) {
                    this.drawSetting(setting, left, right, y, false);
                }
                y += ROW_HEIGHT + 2;
            }
            return;
        }

        for (Module module : this.manager.getModules(this.selected)) {
            module.setAnimation(RenderUtil.ease(module.getAnimation(), module.isEnabled() ? 1.0F : 0.0F));
            this.rows.add(new Row(module, null, y));

            if (y > top && y < bottom - ROW_HEIGHT) {
                boolean hovered = mouseY >= y && mouseY <= y + ROW_HEIGHT && mouseX >= left && mouseX <= right;
                if (hovered) {
                    RenderUtil.rect(left + 4, y, right - 4, y + ROW_HEIGHT,
                            RenderUtil.withAlpha(RenderUtil.surfaceRaised(), 130));
                }

                int pillLeft = left + 8;
                int pillTop = y + 4;
                RenderUtil.panel(pillLeft, pillTop, pillLeft + 14, pillTop + 7,
                        RenderUtil.withAlpha(RenderUtil.accent(), (int) (70 * module.getAnimation())),
                        module.isEnabled() ? RenderUtil.accent() : RenderUtil.border());
                float knob = pillLeft + 1 + module.getAnimation() * 7;
                RenderUtil.rect(knob, pillTop + 1, knob + 5, pillTop + 6,
                        module.isEnabled() ? RenderUtil.accent() : RenderUtil.TEXT_MUTED);

                RenderUtil.text(module.getName(), pillLeft + 20, y + 4,
                        module.isEnabled() ? RenderUtil.accent() : RenderUtil.TEXT);

                if (!module.getSettings().isEmpty()) {
                    String marker = this.expanded.contains(module) ? "-" : "+";
                    RenderUtil.text(marker, right - 74, y + 4, RenderUtil.TEXT_MUTED);
                }

                String key = this.binding == module ? "..." : this.keyName(module);
                int keyLeft = right - 66;
                boolean keyHovered = mouseX >= keyLeft && mouseX <= keyLeft + 58
                        && mouseY >= y + 3 && mouseY <= y + 13;
                RenderUtil.panel(keyLeft, y + 3, keyLeft + 58, y + 13,
                        this.binding == module ? RenderUtil.withAlpha(RenderUtil.accent(), 50) : 0x00000000,
                        keyHovered || this.binding == module ? RenderUtil.accent() : RenderUtil.border());
                RenderUtil.text(key, keyLeft + 29 - RenderUtil.width(key) / 2, y + 4,
                        module.getKeyCode() == 0 ? RenderUtil.TEXT_MUTED : RenderUtil.accent());
            }
            y += ROW_HEIGHT + 1;

            if (!this.expanded.contains(module)) {
                continue;
            }
            for (Setting setting : module.getSettings()) {
                this.rows.add(new Row(module, setting, y));
                if (y > top && y < bottom - ROW_HEIGHT) {
                    this.drawSetting(setting, left, right, y, true);
                }
                y += ROW_HEIGHT + 2;
            }
            y += 2;
        }
    }

    private void drawSetting(Setting setting, int left, int right, int y, boolean indented) {
        int textLeft = left + (indented ? 22 : 10);
        if (indented) {
            RenderUtil.rect(left + 14, y, left + 15, y + ROW_HEIGHT, RenderUtil.border());
        }

        if (setting.getType() == Setting.Type.BOOLEAN) {
            RenderUtil.text(setting.getName(), textLeft, y + 3, RenderUtil.TEXT_MUTED);
            int boxLeft = right - 16;
            RenderUtil.panel(boxLeft, y + 3, boxLeft + 8, y + 11,
                    setting.getBoolean() ? RenderUtil.accent() : 0x00000000,
                    setting.getBoolean() ? RenderUtil.accent() : RenderUtil.border());

        } else if (setting.getType() == Setting.Type.NUMBER) {
            RenderUtil.text(setting.getName(), textLeft, y + 1, RenderUtil.TEXT_MUTED);
            String value = setting.display();
            RenderUtil.text(value, right - RenderUtil.width(value) - 8, y + 1, RenderUtil.accent());

            int barLeft = textLeft;
            int barRight = right - 8;
            int barY = y + 11;
            RenderUtil.rect(barLeft, barY, barRight, barY + 2, RenderUtil.border());
            double progress = (setting.getNumber() - setting.getMin())
                    / (setting.getMax() - setting.getMin());
            RenderUtil.rect(barLeft, barY, barLeft + (barRight - barLeft) * (float) progress,
                    barY + 2, RenderUtil.accent());

        } else {
            RenderUtil.text(setting.getName(), textLeft, y + 3, RenderUtil.TEXT_MUTED);
            String value = setting.getMode();
            RenderUtil.text(value, right - RenderUtil.width(value) - 8, y + 3, RenderUtil.accent());
        }
    }

    private String keyName(Module module) {
        if (module.getKeyCode() == 0) {
            return "unbound";
        }
        return Keyboard.getKeyName(module.getKeyCode());
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        super.mouseClicked(mouseX, mouseY, button);

        int left = this.panelLeft;
        int top = this.panelTop;
        int right = left + PANEL_WIDTH;
        int bottom = top + PANEL_HEIGHT;

        if (this.inHudButton(mouseX, mouseY)) {
            this.mc.displayGuiScreen(new HudEditor(this.manager, this));
            return;
        }

        // nav
        int y = top + 20;
        for (Category category : Category.values()) {
            if (mouseX >= left && mouseX <= left + NAV_WIDTH && mouseY >= y && mouseY <= y + ROW_HEIGHT) {
                this.selected = category;
                this.settingsTab = false;
                this.scroll = 0;
                return;
            }
            y += ROW_HEIGHT + 1;
        }
        int settingsY = this.settingsNavY();
        if (mouseX >= left && mouseX <= left + NAV_WIDTH
                && mouseY >= settingsY && mouseY <= settingsY + ROW_HEIGHT) {
            this.settingsTab = true;
            this.scroll = 0;
            return;
        }

        int contentLeft = left + NAV_WIDTH + 1;
        if (mouseX < contentLeft || mouseX > right || mouseY < top + 16 || mouseY > bottom) {
            if (mouseY < top || mouseY > bottom) {
                this.close();
            }
            return;
        }

        for (Row row : this.rows) {
            if (mouseY < row.y || mouseY > row.y + ROW_HEIGHT) {
                continue;
            }
            if (row.setting == null) {
                Module module = row.module;
                int keyLeft = right - 66;
                if (button == 2 || (button == 0 && mouseX >= keyLeft)) {
                    this.binding = module;
                } else if (button == 0) {
                    module.toggle();
                } else if (button == 1 && !module.getSettings().isEmpty()) {
                    if (!this.expanded.remove(module)) {
                        this.expanded.add(module);
                    }
                }
            } else {
                Setting setting = row.setting;
                if (setting.getType() == Setting.Type.BOOLEAN && button == 0) {
                    setting.toggle();
                } else if (setting.getType() == Setting.Type.MODE && button == 0) {
                    setting.cycleMode();
                } else if (setting.getType() == Setting.Type.NUMBER) {
                    this.draggingSlider = setting;
                }
            }
            return;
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
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            this.scroll = Math.max(0, this.scroll - Integer.signum(wheel) * 14);
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (this.binding != null) {
            if (keyCode == Keyboard.KEY_DELETE || keyCode == Keyboard.KEY_ESCAPE) {
                this.binding.setKeyCode(0);
            } else {
                this.binding.setKeyCode(keyCode);
            }
            this.binding = null;
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RSHIFT) {
            this.close();
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    private void close() {
        Config.save(this.manager);
        this.mc.displayGuiScreen(null);
    }

    @Override
    public void onGuiClosed() {
        Config.save(this.manager);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
