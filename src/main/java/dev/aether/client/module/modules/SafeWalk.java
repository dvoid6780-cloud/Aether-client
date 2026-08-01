package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;

public class SafeWalk extends Module {

    public SafeWalk() {
        super("SafeWalk", "Sneaks automatically at block edges.", Category.PLAYER);
    }

    @Override
    public void onTick() {
        BlockPos below = new BlockPos(mc.thePlayer.posX, mc.thePlayer.posY - 0.6D, mc.thePlayer.posZ);
        boolean edge = mc.theWorld.getBlockState(below).getBlock() == Blocks.air;
        mc.thePlayer.setSneaking(edge && mc.thePlayer.onGround);
    }

    @Override
    public void onDisable() {
        if (mc.thePlayer != null) {
            mc.thePlayer.setSneaking(false);
        }
    }
}
