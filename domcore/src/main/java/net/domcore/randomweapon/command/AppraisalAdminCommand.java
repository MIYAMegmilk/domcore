/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Villager
 *  org.bukkit.inventory.ItemStack
 *  org.jetbrains.annotations.NotNull
 */
package net.domcore.randomweapon.command;

import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.manager.SandbagManager;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class AppraisalAdminCommand
implements CommandExecutor {
    private final SandbagManager sandbagManager;
    private final PDCManager pdcManager;

    public AppraisalAdminCommand(SandbagManager sandbagManager, PDCManager pDCManager) {
        this.sandbagManager = sandbagManager;
        this.pdcManager = pDCManager;
    }

    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String string, @NotNull String[] stringArray) {
        if (commandSender instanceof Player) {
            Player player = (Player)commandSender;
            if (!player.hasPermission("domcore.admin")) {
                return true;
            }
            if (stringArray.length > 0) {
                String string2 = stringArray[0].toLowerCase();
                if (string2.equals("spawn")) {
                    Villager villager = (Villager)player.getWorld().spawn(player.getLocation(), Villager.class);
                    villager.customName((Component)Component.text((String)"\u00a76\u00a7l\u6b66\u5668\u9451\u5b9a\u58eb"));
                    villager.setCustomNameVisible(true);
                    villager.setAI(false);
                    villager.setInvulnerable(true);
                    villager.setRemoveWhenFarAway(false);
                    this.pdcManager.setAppraiserNpc((Entity)villager, true);
                    player.sendMessage("\u00a7a\u9451\u5b9a\u58eb\u3092\u53ec\u559a\u3057\u307e\u3057\u305f\u3002");
                    return true;
                }
                if (string2.equals("spawnshop")) {
                    Villager villager = (Villager)player.getWorld().spawn(player.getLocation(), Villager.class);
                    villager.customName((Component)Component.text((String)"\u00a76\u00a7l\u6b66\u5668\u5546\u4eba"));
                    villager.setCustomNameVisible(true);
                    villager.setAI(false);
                    villager.setInvulnerable(true);
                    villager.setRemoveWhenFarAway(false);
                    this.pdcManager.setShopNpc((Entity)villager, true);
                    player.sendMessage("\u00a7a\u6b66\u5668\u5546\u4eba\u3092\u53ec\u559a\u3057\u307e\u3057\u305f\u3002");
                    return true;
                }
                if (string2.equals("removeshop")) {
                    int n = 0;
                    for (Entity entity : player.getNearbyEntities(5.0, 5.0, 5.0)) {
                        if (!(entity instanceof Villager) || !this.pdcManager.isShopNpc(entity)) continue;
                        entity.remove();
                        ++n;
                    }
                    player.sendMessage("\u00a7e\u5468\u56f2\u306e\u6b66\u5668\u5546\u4eba\u3092 " + n + " \u4f53\u9664\u53bb\u3057\u307e\u3057\u305f\u3002");
                    return true;
                }
                if (string2.equals("removeappraiser")) {
                    int n = 0;
                    for (Entity entity : player.getNearbyEntities(5.0, 5.0, 5.0)) {
                        if (!(entity instanceof Villager) || !this.pdcManager.isAppraiserNpc(entity) && (entity.getCustomName() == null || !entity.getCustomName().contains("\u9451\u5b9a\u58eb"))) continue;
                        entity.remove();
                        ++n;
                    }
                    player.sendMessage("\u00a7e\u5468\u56f2\u306e\u9451\u5b9a\u58eb\u3092 " + n + " \u4f53\u9664\u53bb\u3057\u307e\u3057\u305f\u3002");
                    return true;
                }
                if (string2.equals("getsandbag")) {
                    player.getInventory().addItem(new ItemStack[]{this.sandbagManager.createSandbagItem()});
                    player.sendMessage("\u00a7a\u30b5\u30f3\u30c9\u30d0\u30c3\u30b0\u30a2\u30a4\u30c6\u30e0\u3092\u4ed8\u4e0e\u3057\u307e\u3057\u305f\u3002");
                    return true;
                }
            }
            return false;
        }
        return true;
    }
}

