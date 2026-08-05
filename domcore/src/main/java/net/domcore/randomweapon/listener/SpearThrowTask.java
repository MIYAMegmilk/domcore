/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.FluidCollisionMode
 *  org.bukkit.Location
 *  org.bukkit.Sound
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.ItemDisplay
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.scheduler.BukkitRunnable
 *  org.bukkit.util.RayTraceResult
 *  org.bukkit.util.Vector
 */
package net.domcore.randomweapon.listener;

import net.domcore.DomCorePlugin;
import net.domcore.randomweapon.manager.PDCManager;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

final class SpearThrowTask
extends BukkitRunnable {
    private final Player shooter;
    private final ItemStack spearItem;
    private final PDCManager pdcManager;
    private final ItemDisplay display;
    private final Vector velocity;
    private final Location loc;
    private boolean isStuck = false;
    private int ticksLived = 0;

    public SpearThrowTask(Player player, ItemStack itemStack, PDCManager pDCManager, ItemDisplay itemDisplay, Vector vector, DomCorePlugin domCorePlugin) {
        this.shooter = player;
        this.spearItem = itemStack;
        this.pdcManager = pDCManager;
        this.display = itemDisplay;
        this.velocity = vector;
        this.loc = player.getEyeLocation().clone();
    }

    public void run() {
        if (this.ticksLived <= 200 && this.display.isValid()) {
            ++this.ticksLived;
            if (!this.isStuck) {
                double d = this.velocity.length();
                Vector vector = this.velocity.clone().normalize();
                RayTraceResult rayTraceResult = this.loc.getWorld().rayTrace(this.loc, vector, d, FluidCollisionMode.NEVER, true, 0.3, entity -> entity != this.shooter && entity instanceof LivingEntity);
                if (rayTraceResult != null) {
                    if (rayTraceResult.getHitBlock() != null) {
                        this.loc.add(vector.multiply(rayTraceResult.getHitPosition().distance(this.loc.toVector())));
                        this.loc.subtract(vector.multiply(0.3));
                        this.loc.setDirection(this.velocity);
                        this.display.teleport(this.loc);
                        this.isStuck = true;
                        this.loc.getWorld().playSound(this.loc, Sound.ITEM_TRIDENT_HIT_GROUND, 1.0f, 1.0f);
                        return;
                    }
                    if (rayTraceResult.getHitEntity() != null) {
                        LivingEntity livingEntity = (LivingEntity)rayTraceResult.getHitEntity();
                        double d2 = 3.0;
                        double d3 = this.shooter.getLocation().distance(livingEntity.getLocation());
                        if (d3 > 1.0) {
                            double d4 = Math.min(3.0, d3 - 1.0) / 3.0;
                            d2 = 3.0 + 6.0 * d4;
                        }
                        livingEntity.damage(d2, (Entity)this.shooter);
                        this.loc.getWorld().playSound(livingEntity.getLocation(), Sound.ITEM_TRIDENT_HIT, 1.0f, 1.0f);
                        this.loc.add(vector.multiply(rayTraceResult.getHitPosition().distance(this.loc.toVector())));
                        this.loc.setDirection(this.velocity);
                        this.display.teleport(this.loc);
                        this.isStuck = true;
                        return;
                    }
                }
                this.loc.add(this.velocity);
                this.velocity.setY(this.velocity.getY() - 0.05);
                this.velocity.multiply(0.99);
                this.loc.setDirection(this.velocity);
                this.display.teleport(this.loc);
            }
        } else {
            this.display.remove();
            this.cancel();
        }
    }
}

