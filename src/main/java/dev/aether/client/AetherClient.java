package dev.aether.client;

import dev.aether.client.gui.ClickGui;
import dev.aether.client.gui.HudRenderer;
import dev.aether.client.module.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

/**
 * Aether Client - entry point.
 *
 * Default keys:
 *   RSHIFT ... open the ClickGUI
 *   R ........ KillAura
 *   CTRL ..... Sprint (toggle)
 *   B ........ Fullbright
 */
@Mod(modid = AetherClient.MODID, name = AetherClient.NAME, version = AetherClient.VERSION)
public class AetherClient {

    public static final String MODID = "aether";
    public static final String NAME = "Aether Client";
    public static final String VERSION = "1.0.0";

    public static AetherClient INSTANCE;

    private ModuleManager moduleManager;
    private HudRenderer hudRenderer;
    private KeyBinding openGuiKey;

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
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) {
            return;
        }
        this.moduleManager.onTick();
    }

    public ModuleManager getModuleManager() {
        return this.moduleManager;
    }
}
