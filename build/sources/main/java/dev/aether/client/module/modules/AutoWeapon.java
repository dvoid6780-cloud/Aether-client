package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;

public class AutoWeapon extends Module {

    public AutoWeapon() {
        super("AutoWeapon", "Switches to your strongest weapon in combat.", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.currentScreen != null) {
            return;
        }
        int bestSlot = -1;
        int bestScore = 0;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
            if (stack == null) {
                continue;
            }
            int score = 0;
            if (stack.getItem() instanceof ItemSword) {
                score = 20 + ((ItemSword) stack.getItem()).getItemEnchantability();
            } else if (stack.getItem() instanceof ItemTool) {
                score = 5;
            }
            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }
        if (bestSlot >= 0) {
            mc.thePlayer.inventory.currentItem = bestSlot;
        }
    }
}
