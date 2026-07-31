package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.input.Keyboard;

public class KillAura extends Module {

    private final Setting range = Setting.number("Range", 3.5D, 3.0D, 6.0D);
    private final Setting cps = Setting.number("CPS", 12.0D, 1.0D, 20.0D);
    private final Setting playersOnly = Setting.bool("Players Only", true);
    private final Setting sort = Setting.mode("Sort", "Distance", "Distance", "Health");

    private long lastAttack;

    public KillAura() {
        super("KillAura", "Automatically attacks nearby entities.", Category.COMBAT, Keyboard.KEY_R);
        this.addSettings(this.range, this.cps, this.playersOnly, this.sort);
    }

    @Override
    public void onTick() {
        EntityLivingBase target = this.findTarget();
        if (target == null) {
            return;
        }

        long delay = (long) (1000.0D / Math.max(1.0D, this.cps.getNumber()));
        long now = System.currentTimeMillis();
        if (now - this.lastAttack < delay) {
            return;
        }
        this.lastAttack = now;

        mc.thePlayer.swingItem();
        mc.playerController.attackEntity(mc.thePlayer, target);
    }

    private EntityLivingBase findTarget() {
        EntityLivingBase best = null;
        double bestScore = Double.MAX_VALUE;

        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (!(entity instanceof EntityLivingBase)) {
                continue;
            }
            EntityLivingBase living = (EntityLivingBase) entity;
            if (living == mc.thePlayer || living.isDead || living.getHealth() <= 0.0F) {
                continue;
            }
            if (this.playersOnly.getBoolean() && !(living instanceof EntityPlayer)) {
                continue;
            }
            double distance = mc.thePlayer.getDistanceToEntity(living);
            if (distance > this.range.getNumber()) {
                continue;
            }

            double score = this.sort.isMode("Health") ? living.getHealth() : distance;
            if (score < bestScore) {
                bestScore = score;
                best = living;
            }
        }
        return best;
    }

    @Override
    public String getHudSuffix() {
        return String.valueOf(this.range.getNumber());
    }
}
