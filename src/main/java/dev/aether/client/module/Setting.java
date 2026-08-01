package dev.aether.client.module;

import java.util.Arrays;
import java.util.List;

/** A single configurable value belonging to a module or to the theme. */
public class Setting {

    public enum Type { BOOLEAN, NUMBER, MODE }

    private final String name;
    private final Type type;

    private boolean booleanValue;
    private double numberValue;
    private double min;
    private double max;
    private double step = 0.1D;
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

    public static Setting number(String name, double value, double min, double max, double step) {
        Setting setting = number(name, value, min, max);
        setting.step = step;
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
    public int getInt() { return (int) Math.round(this.numberValue); }
    public double getStep() { return this.step; }

    public void setNumber(double value) {
        double clamped = Math.max(this.min, Math.min(this.max, value));
        if (this.step > 0.0D) {
            clamped = this.min + Math.round((clamped - this.min) / this.step) * this.step;
            clamped = Math.max(this.min, Math.min(this.max, clamped));
        }
        this.numberValue = clamped;
    }

    public double getMin() { return this.min; }
    public double getMax() { return this.max; }

    public String getMode() { return this.modeValue; }
    public List<String> getModes() { return this.modes; }
    public boolean isMode(String candidate) { return this.modeValue.equalsIgnoreCase(candidate); }

    public void setMode(String value) {
        if (this.modes.contains(value)) {
            this.modeValue = value;
        }
    }

    public void cycleMode() {
        int index = this.modes.indexOf(this.modeValue);
        this.modeValue = this.modes.get((index + 1) % this.modes.size());
    }

    public String display() {
        if (this.type == Type.BOOLEAN) {
            return this.booleanValue ? "on" : "off";
        }
        if (this.type == Type.MODE) {
            return this.modeValue;
        }
        if (this.step >= 1.0D) {
            return String.valueOf(this.getInt());
        }
        return String.format("%.1f", this.numberValue);
    }

    public String serialize() {
        if (this.type == Type.BOOLEAN) return String.valueOf(this.booleanValue);
        if (this.type == Type.MODE) return this.modeValue;
        return String.valueOf(this.numberValue);
    }

    public void deserialize(String value) {
        try {
            if (this.type == Type.BOOLEAN) {
                this.booleanValue = Boolean.parseBoolean(value);
            } else if (this.type == Type.MODE) {
                this.setMode(value);
            } else {
                this.setNumber(Double.parseDouble(value));
            }
        } catch (Exception ignored) { }
    }
}
