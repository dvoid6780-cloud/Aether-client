package dev.aether.client.module;

import dev.aether.client.module.modules.Animations;
import dev.aether.client.module.modules.AntiAFK;
import dev.aether.client.module.modules.ArrayListModule;
import dev.aether.client.module.modules.AutoClicker;
import dev.aether.client.module.modules.AutoGG;
import dev.aether.client.module.modules.AutoLog;
import dev.aether.client.module.modules.AutoRespawn;
import dev.aether.client.module.modules.AutoTool;
import dev.aether.client.module.modules.AutoWalk;
import dev.aether.client.module.modules.AutoWeapon;
import dev.aether.client.module.modules.Clock;
import dev.aether.client.module.modules.Coordinates;
import dev.aether.client.module.modules.CpsDisplay;
import dev.aether.client.module.modules.Criticals;
import dev.aether.client.module.modules.FovChanger;
import dev.aether.client.module.modules.FpsDisplay;
import dev.aether.client.module.modules.Fullbright;
import dev.aether.client.module.modules.HighJump;
import dev.aether.client.module.modules.KeystrokesModule;
import dev.aether.client.module.modules.KillAura;
import dev.aether.client.module.modules.NoBob;
import dev.aether.client.module.modules.NoFall;
import dev.aether.client.module.modules.NoHurtCam;
import dev.aether.client.module.modules.NoSlow;
import dev.aether.client.module.modules.Reach;
import dev.aether.client.module.modules.SafeWalk;
import dev.aether.client.module.modules.Speed;
import dev.aether.client.module.modules.Sprint;
import dev.aether.client.module.modules.Step;
import dev.aether.client.module.modules.TimeChanger;
import dev.aether.client.module.modules.Velocity;
import dev.aether.client.module.modules.Watermark;
import dev.aether.client.module.modules.WeatherChanger;
import dev.aether.client.module.modules.Zoom;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {

    public static ModuleManager INSTANCE;

    private final List<Module> modules = new ArrayList<Module>();

    public ModuleManager() {
        INSTANCE = this;

        // Combat
        this.modules.add(new KillAura());
        this.modules.add(new AutoClicker());
        this.modules.add(new Criticals());
        this.modules.add(new Velocity());
        this.modules.add(new Reach());
        this.modules.add(new AutoWeapon());

        // Movement
        this.modules.add(new Sprint());
        this.modules.add(new Speed());
        this.modules.add(new NoSlow());
        this.modules.add(new Step());
        this.modules.add(new HighJump());
        this.modules.add(new AutoWalk());

        // Render
        this.modules.add(new Fullbright());
        this.modules.add(new Animations());
        this.modules.add(new NoHurtCam());
        this.modules.add(new NoBob());
        this.modules.add(new FovChanger());
        this.modules.add(new Zoom());

        // Player
        this.modules.add(new NoFall());
        this.modules.add(new AutoTool());
        this.modules.add(new AutoRespawn());
        this.modules.add(new AntiAFK());
        this.modules.add(new SafeWalk());

        // World
        this.modules.add(new AutoGG());
        this.modules.add(new TimeChanger());
        this.modules.add(new WeatherChanger());
        this.modules.add(new AutoLog());

        // HUD
        this.modules.add(new ArrayListModule());
        this.modules.add(new KeystrokesModule());
        this.modules.add(new FpsDisplay());
        this.modules.add(new Coordinates());
        this.modules.add(new CpsDisplay());
        this.modules.add(new Watermark());
        this.modules.add(new Clock());
    }

    public void onTick() {
        for (Module module : this.modules) {
            if (module.isEnabled()) {
                module.onTick();
            }
        }
    }

    public void onKeyPressed(int keyCode) {
        if (keyCode == 0) {
            return;
        }
        for (Module module : this.modules) {
            if (module.getKeyCode() == keyCode) {
                module.toggle();
            }
        }
    }

    public List<Module> getModules() {
        return this.modules;
    }

    public List<Module> getModules(Category category) {
        List<Module> result = new ArrayList<Module>();
        for (Module module : this.modules) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }
        return result;
    }

    public Module getModule(String name) {
        for (Module module : this.modules) {
            if (module.getName().equalsIgnoreCase(name)) {
                return module;
            }
        }
        return null;
    }

    public boolean isEnabled(String name) {
        Module module = this.getModule(name);
        return module != null && module.isEnabled();
    }

    public int enabledCount() {
        int count = 0;
        for (Module module : this.modules) {
            if (module.isEnabled()) {
                count++;
            }
        }
        return count;
    }
}
