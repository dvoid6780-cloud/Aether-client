package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class ArrayListModule extends Module {

    public final Setting sort = Setting.mode("Sort", "Length", "Length", "Alphabetical");
    public final Setting showValues = Setting.bool("Show Values", true);
    public final Setting rainbow = Setting.bool("Category Colors", true);

    public ArrayListModule() {
        super("ArrayList", "Active module list on screen.", Category.HUD);
        this.addSettings(this.sort, this.showValues, this.rainbow);
        this.setEnabled(true);
    }
}
