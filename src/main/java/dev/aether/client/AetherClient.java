package dev.aether.client;

import dev.aether.client.gui.ClickGui;
import dev.aether.client.gui.HudRenderer;
import dev.aether.client.module.ModuleManager;
import dev.aether.client.util.ClickTracker;
import dev.aether.client.util.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * Aether Client - entry point.
 *
 * RSHIFT opens the ClickGUI (changeable in Minecraft's own Controls screen).
 * Every module starts unbound - bind them yourself in the ClickGUI.
 */
@Mod(modid = AetherClient.MODID, name = AetherClient.NAME, version = AetherClient.VERSION)
public class AetherClient {

    public static final String MODID = "aether";
    public static final String NAME = "Aether Client";
    public static final String VERSION = "1.1.0";

    public static AetherClient INSTANCE;

    private ModuleManager moduleManager;
    private HudRenderer hudRenderer;
    private KeyBinding openGuiKey;
    private boolean loadedConfig;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        INSTANCE = this;

        this.moduleManager = new ModuleManager();
        this.hudRenderer = new HudRenderer(this.moduleManager);

        this.openGuiKey = new KeyBinding("Open ClickGUI", Keyboard.KEY_RSHIFT, "Aether Client");
        ClientRegistry.registerKeyBinding(this.openGuiKey);

        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(this.hudRenderer);

        System.out.println("[Aether] loaded " + this.moduleManager.getModules().size() + " modules");
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (!Keyboard.getEventKeyState()) {
            return;
        }
        int key = Keyboard.getEventKey();

        if (key == this.openGuiKey.getKeyCode()) {
            Minecraft.getMinecraft().displayGuiScreen(new ClickGui(this.moduleManager));
            return;
        }
        this.moduleManager.onKeyPressed(key);
    }

    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        if (!Mouse.getEventButtonState()) {
            return;
        }
        if (Mouse.getEventButton() == 0) {
            ClickTracker.addLeft();
        } else if (Mouse.getEventButton() == 1) {
            ClickTracker.addRight();
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) {
            return;
        }
        if (!this.loadedConfig) {
            this.loadedConfig = true;
            Config.load(this.moduleManager);
        }
        this.moduleManager.onTick();
    }

    public ModuleManager getModuleManager() {
        return this.moduleManager;
    }
}
