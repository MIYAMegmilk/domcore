/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDeathEvent
 *  org.bukkit.inventory.ItemStack
 */
package net.domcore.randomweapon.listener;

import java.util.Optional;
import net.domcore.randomweapon.manager.LoreManager;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.model.WeaponStats;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

public final class KillListener
implements Listener {
    private final PDCManager pdcManager;
    private final LoreManager loreManager;

    public KillListener(PDCManager pDCManager, LoreManager loreManager) {
        this.pdcManager = pDCManager;
        this.loreManager = loreManager;
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onEntityDeath(EntityDeathEvent entityDeathEvent) {
        Optional<WeaponStats> optional;
        ItemStack itemStack;
        LivingEntity livingEntity = entityDeathEvent.getEntity();
        Player player = livingEntity.getKiller();
        if (player != null && (itemStack = player.getInventory().getItemInMainHand()) != null && !itemStack.getType().isAir() && !(optional = this.pdcManager.readStats(itemStack)).isEmpty()) {
            WeaponStats weaponStats = optional.get();
            if (livingEntity instanceof Player) {
                int n = this.pdcManager.getPlayerKills(itemStack) + 1;
                this.pdcManager.setPlayerKills(itemStack, n);
                int n2 = this.pdcManager.getMobKills(itemStack);
                int n3 = this.pdcManager.getBrokenBlocks(itemStack);
                int n4 = this.pdcManager.getTilledBlocks(itemStack);
                int n5 = this.pdcManager.getRangedHits(itemStack);
                this.loreManager.applyLore(itemStack, weaponStats, n, n2, n3, n4, n5);
            } else {
                int n = this.pdcManager.getPlayerKills(itemStack);
                int n6 = this.pdcManager.getMobKills(itemStack) + 1;
                this.pdcManager.setMobKills(itemStack, n6);
                int n7 = this.pdcManager.getBrokenBlocks(itemStack);
                int n8 = this.pdcManager.getTilledBlocks(itemStack);
                int n9 = this.pdcManager.getRangedHits(itemStack);
                this.loreManager.applyLore(itemStack, weaponStats, n, n6, n7, n8, n9);
            }
        }
    }
}

