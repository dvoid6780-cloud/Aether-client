package dev.aether.client.module;

import dev.aether.client.module.modules.AutoGG;
import dev.aether.client.module.modules.ArrayListModule;
import dev.aether.client.module.modules.Fullbright;
import dev.aether.client.module.modules.FpsDisplay;
import dev.aether.client.module.modules.KeystrokesModule;
import dev.aether.client.module.modules.KillAura;
import dev.aether.client.module.modules.NoFall;
import dev.aether.client.module.modules.Sprint;
import dev.aether.client.module.modules.Coordinates;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {

    private final List<Module> modules = new ArrayList<Module>();

    public ModuleManager() {
        this.modules.add(new KillAura());
        this.modules.add(new Sprint());
        this.modules.add(new Fullbright());
        this.modules.add(new NoFall());
        this.modules.add(new AutoGG());
        this.modules.add(new ArrayListModule());
        this.modules.add(new KeystrokesModule());
        this.modules.add(new FpsDisplay());
        this.modules.add(new Coordinates());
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
}
