package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class ArrayListModule extends Module {

    public final Setting sort = Setting.mode("Sort", "Length", "Length", "Alphabetical");
    public final Setting showValues = Setting.bool("Show Values", true);
    public final Setting rainbow = Setting.bool("Category Colors", true);
    public final Setting background = Setting.bool("Background", true);
    public final Setting sideBar = Setting.bool("Side Bar", true);

    public ArrayListModule() {
        super("ArrayList", "Active module list on screen.", Category.HUD);
        this.addSettings(this.sort, this.showValues, this.rainbow, this.background, this.sideBar);
        this.setEnabled(true);
    }
}
