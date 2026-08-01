package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AutoGG extends Module {

    private final Setting message = Setting.mode("Message", "gg", "gg", "good game", "gf");

    private long sendAt = -1L;

    public AutoGG() {
        super("AutoGG", "Sends GG at the end of a match.", Category.WORLD);
        this.addSettings(this.message);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        if (!this.isEnabled() || event.message == null) {
            return;
        }
        String text = event.message.getUnformattedText().toLowerCase();
        boolean matchOver = text.contains("winner") || text.contains("game over")
                || text.contains("victory") || text.contains("1st place");

        if (matchOver && this.sendAt < 0L) {
            this.sendAt = System.currentTimeMillis() + 1000L;
        }
    }

    @Override
    public void onTick() {
        if (this.sendAt > 0L && System.currentTimeMillis() >= this.sendAt) {
            mc.thePlayer.sendChatMessage(this.message.getMode());
            this.sendAt = -1L;
        }
    }
}
