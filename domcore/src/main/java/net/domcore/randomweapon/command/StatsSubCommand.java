/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 */
package net.domcore.randomweapon.command;

import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.model.SpecialEffect;
import net.domcore.randomweapon.util.WeaponTypeUtil;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class StatsSubCommand {
    private final PDCManager pdcManager;

    public StatsSubCommand(PDCManager pDCManager) {
        this.pdcManager = pDCManager;
    }

    public void execute(Player player) {
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        this.pdcManager.readStats(itemStack).ifPresentOrElse(weaponStats -> {
            player.sendMessage("\u00a78\u00a7m--------------------------------");
            player.sendMessage("\u00a7f\u54c1\u8cea: " + weaponStats.quality().getDisplayName());
            player.sendMessage("\u00a7f\u30dc\u30fc\u30ca\u30b9\u6570\u5024: \u00a7e+" + weaponStats.bonusAttackDamage());
            if (WeaponTypeUtil.isWeapon(itemStack.getType())) {
                player.sendMessage(String.format("\u00a7f\u8ffd\u52a0\u653b\u6483\u901f\u5ea6: \u00a7e+%.2f", weaponStats.bonusAttackSpeed()));
            }
            player.sendMessage("\u00a7f\u8ffd\u52a0\u8010\u4e45\u5024: \u00a7a+" + weaponStats.bonusDurability());
            if (weaponStats.hasNoSpecialEffects()) {
                player.sendMessage("\u00a7f\u7279\u6b8a\u52b9\u679c: \u00a77\u306a\u3057");
            } else {
                player.sendMessage("\u00a7f\u7279\u6b8a\u52b9\u679c:");
                for (SpecialEffect specialEffect : weaponStats.specialEffects()) {
                    player.sendMessage(" \u00a77- \u00a7b" + specialEffect.getDisplayName());
                }
            }
            player.sendMessage("\u00a78\u00a7m--------------------------------");
        }, () -> player.sendMessage("\u00a7c\u3053\u306e\u30a2\u30a4\u30c6\u30e0\u306b\u306f\u500b\u4f53\u5024\u30c7\u30fc\u30bf\u304c\u3042\u308a\u307e\u305b\u3093\u3002"));
    }
}

