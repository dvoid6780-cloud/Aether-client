package dev.aether.client.module;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

/** Base class every module extends. */
public abstract class Module {

    protected static final Minecraft mc = Minecraft.getMinecraft();

    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting> settings = new ArrayList<Setting>();

    private int keyCode;
    private boolean enabled;
    /** Animation progress 0..1, used by the ArrayList and ClickGUI. */
    private float animation;

    public Module(String name, String description, Category category, int keyCode) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.keyCode = keyCode;
    }

    public Module(String name, String description, Category category) {
        this(name, description, category, 0);
    }

    protected void addSettings(Setting... toAdd) {
        for (Setting setting : toAdd) {
            this.settings.add(setting);
        }
    }

    public void onEnable() { }
    public void onDisable() { }
    public void onTick() { }

    public void toggle() {
        this.enabled = !this.enabled;
        if (this.enabled) {
            this.onEnable();
        } else {
            this.onDisable();
        }
    }

    public void setEnabled(boolean value) {
        if (value != this.enabled) {
            this.toggle();
        }
    }

    public String getName() { return this.name; }
    public String getDescription() { return this.description; }
    public Category getCategory() { return this.category; }
    public List<Setting> getSettings() { return this.settings; }

    public int getKeyCode() { return this.keyCode; }
    public void setKeyCode(int keyCode) { this.keyCode = keyCode; }

    public boolean isEnabled() { return this.enabled; }

    public float getAnimation() { return this.animation; }
    public void setAnimation(float animation) { this.animation = animation; }

    /** Suffix shown next to the name in the ArrayList, e.g. "Speed [Strafe]". */
    public String getHudSuffix() { return null; }
}
