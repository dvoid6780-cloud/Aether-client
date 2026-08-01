package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;

public class KeystrokesModule extends Module {

    public final Setting showMouse = Setting.bool("Mouse Buttons", true);
    public final Setting showSpace = Setting.bool("Space Bar", true);

    public KeystrokesModule() {
        super("Keystrokes", "On-screen WASD display.", Category.HUD);
        this.addSettings(this.showMouse, this.showSpace);
        this.setEnabled(true);
    }
}
