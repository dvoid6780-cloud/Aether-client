package dev.aether.client.module.modules;

import dev.aether.client.module.Category;
import dev.aether.client.module.Module;
import dev.aether.client.module.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class KillAura extends Module {

    public final Setting range = Setting.number("Range", 3.5D, 3.0D, 6.0D, 0.1D);
    public final Setting cps = Setting.number("CPS", 12.0D, 1.0D, 20.0D, 1.0D);
    public final Setting playersOnly = Setting.bool("Players Only", true);
    public final Setting ignoreTeammates = Setting.bool("Ignore Invisible", false);
    public final Setting sort = Setting.mode("Sort", "Distance", "Distance", "Health", "Angle");
    public final Setting swing = Setting.bool("Swing", true);

    private long lastAttack;

    public KillAura() {
        super("KillAura", "Automatically attacks nearby entities.", Category.COMBAT);
        this.addSettings(this.range, this.cps, this.playersOnly, this.ignoreTeammates, this.sort, this.swing);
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

        if (this.swing.getBoolean()) {
            mc.thePlayer.swingItem();
        }
        mc.playerController.attackEntity(mc.thePlayer, target);
    }

    /** Reach extends the range KillAura is allowed to use. */
    private double effectiveRange() {
        double value = this.range.getNumber();
        if (dev.aether.client.module.ModuleManager.INSTANCE != null) {
            dev.aether.client.module.Module reach =
                    dev.aether.client.module.ModuleManager.INSTANCE.getModule("Reach");
            if (reach != null && reach.isEnabled() && reach instanceof Reach) {
                value = Math.max(value, ((Reach) reach).blocks.getNumber());
            }
        }
        return value;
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
            if (this.ignoreTeammates.getBoolean() && living.isInvisible()) {
                continue;
            }
            double distance = mc.thePlayer.getDistanceToEntity(living);
            if (distance > this.effectiveRange()) {
                continue;
            }

            double score = distance;
            if (this.sort.isMode("Health")) {
                score = living.getHealth();
            } else if (this.sort.isMode("Angle")) {
                score = Math.abs(living.rotationYaw - mc.thePlayer.rotationYaw);
            }
            if (score < bestScore) {
                bestScore = score;
                best = living;
            }
        }
        return best;
    }

    @Override
    public String getHudSuffix() {
        return this.sort.getMode();
    }
}
