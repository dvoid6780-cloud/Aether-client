package dev.aether.client.module;

import java.util.Arrays;
import java.util.List;

/** A single configurable value belonging to a module. */
public class Setting {

    public enum Type { BOOLEAN, NUMBER, MODE }

    private final String name;
    private final Type type;

    private boolean booleanValue;
    private double numberValue;
    private double min;
    private double max;
    private String modeValue;
    private List<String> modes;

    private Setting(String name, Type type) {
        this.name = name;
        this.type = type;
    }

    public static Setting bool(String name, boolean value) {
        Setting setting = new Setting(name, Type.BOOLEAN);
        setting.booleanValue = value;
        return setting;
    }

    public static Setting number(String name, double value, double min, double max) {
        Setting setting = new Setting(name, Type.NUMBER);
        setting.numberValue = value;
        setting.min = min;
        setting.max = max;
        return setting;
    }

    public static Setting mode(String name, String value, String... options) {
        Setting setting = new Setting(name, Type.MODE);
        setting.modeValue = value;
        setting.modes = Arrays.asList(options);
        return setting;
    }

    public String getName() { return this.name; }
    public Type getType() { return this.type; }

    public boolean getBoolean() { return this.booleanValue; }
    public void setBoolean(boolean value) { this.booleanValue = value; }
    public void toggle() { this.booleanValue = !this.booleanValue; }

    public double getNumber() { return this.numberValue; }
    public float getFloat() { return (float) this.numberValue; }
    public int getInt() { return (int) this.numberValue; }

    public void setNumber(double value) {
        this.numberValue = Math.max(this.min, Math.min(this.max, value));
    }

    public double getMin() { return this.min; }
    public double getMax() { return this.max; }

    public String getMode() { return this.modeValue; }
    public List<String> getModes() { return this.modes; }
    public boolean isMode(String candidate) { return this.modeValue.equalsIgnoreCase(candidate); }

    public void cycleMode() {
        int index = this.modes.indexOf(this.modeValue);
        this.modeValue = this.modes.get((index + 1) % this.modes.size());
    }
}
