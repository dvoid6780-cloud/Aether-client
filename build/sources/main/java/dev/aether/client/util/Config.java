package dev.aether.client.util;

import dev.aether.client.module.Module;
import dev.aether.client.module.ModuleManager;
import dev.aether.client.module.Setting;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

/** Saves modules, keybinds, theme and HUD positions to config/aether.properties. */
public class Config {

    private static File file() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "config");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, "aether.properties");
    }

    public static void save(ModuleManager manager) {
        Properties properties = new Properties();
        for (Module module : manager.getModules()) {
            String base = "module." + module.getName();
            properties.setProperty(base + ".enabled", String.valueOf(module.isEnabled()));
            properties.setProperty(base + ".key", String.valueOf(module.getKeyCode()));
            for (Setting setting : module.getSettings()) {
                properties.setProperty(base + ".s." + setting.getName(), setting.serialize());
            }
        }
        for (Setting setting : Theme.INSTANCE.getSettings()) {
            properties.setProperty("theme." + setting.getName(), setting.serialize());
        }
        for (HudElement element : HudLayout.INSTANCE.getElements()) {
            properties.setProperty("hud." + element.getName() + ".x", String.valueOf(element.getX()));
            properties.setProperty("hud." + element.getName() + ".y", String.valueOf(element.getY()));
        }
        FileOutputStream stream = null;
        try {
            stream = new FileOutputStream(file());
            properties.store(stream, "Aether Client");
        } catch (Exception ignored) {
        } finally {
            close(stream);
        }
    }

    public static void load(ModuleManager manager) {
        File target = file();
        if (!target.exists()) {
            return;
        }
        Properties properties = new Properties();
        FileInputStream stream = null;
        try {
            stream = new FileInputStream(target);
            properties.load(stream);
        } catch (Exception ignored) {
            return;
        } finally {
            close(stream);
        }

        for (Module module : manager.getModules()) {
            String base = "module." + module.getName();
            String key = properties.getProperty(base + ".key");
            if (key != null) {
                try {
                    module.setKeyCode(Integer.parseInt(key));
                } catch (NumberFormatException ignored) { }
            }
            for (Setting setting : module.getSettings()) {
                String value = properties.getProperty(base + ".s." + setting.getName());
                if (value != null) {
                    setting.deserialize(value);
                }
            }
            String enabled = properties.getProperty(base + ".enabled");
            if ("true".equals(enabled)) {
                module.setEnabled(true);
            }
        }
        for (Setting setting : Theme.INSTANCE.getSettings()) {
            String value = properties.getProperty("theme." + setting.getName());
            if (value != null) {
                setting.deserialize(value);
            }
        }
        for (HudElement element : HudLayout.INSTANCE.getElements()) {
            String x = properties.getProperty("hud." + element.getName() + ".x");
            String y = properties.getProperty("hud." + element.getName() + ".y");
            if (x != null && y != null) {
                try {
                    element.setPosition(Integer.parseInt(x), Integer.parseInt(y));
                } catch (NumberFormatException ignored) { }
            }
        }
    }

    private static void close(java.io.Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Exception ignored) { }
        }
    }
}
