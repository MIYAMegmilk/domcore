/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.CraftItemEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.plugin.Plugin
 */
package net.domcore.randomweapon.listener;

import net.domcore.randomweapon.manager.LoreManager;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.util.WeaponTypeUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public final class CraftingListener
implements Listener {
    private final PDCManager pdcManager;
    private final Plugin plugin;
    private final LoreManager loreManager;

    public CraftingListener(PDCManager pDCManager, Plugin plugin, LoreManager loreManager) {
        this.pdcManager = pDCManager;
        this.plugin = plugin;
        this.loreManager = loreManager;
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onCraft(CraftItemEvent craftItemEvent) {
        ItemStack itemStack = craftItemEvent.getCurrentItem();
        if (itemStack != null && itemStack.getType() != Material.AIR && WeaponTypeUtil.isWeapon(itemStack.getType())) {
            if (craftItemEvent.isShiftClick()) {
                Player player = (Player)craftItemEvent.getWhoClicked();
                Material material = itemStack.getType();
                ItemStack[] itemStackArray = player.getInventory().getContents();
                boolean[] blArray = new boolean[itemStackArray.length];
                for (int i = 0; i < itemStackArray.length; ++i) {
                    blArray[i] = itemStackArray[i] == null || itemStackArray[i].getType() == Material.AIR;
                }
                // ラムダ内の変数名が外側と衝突していた（逆コンパイラは名前の重複を気にしない）。
                // 中身は「1tick後にインベントリを取り直し、空だったスロットに入った同種のアイテムを未鑑定にする」処理。
                Bukkit.getScheduler().runTask(this.plugin, () -> {
                    ItemStack[] afterContents = player.getInventory().getContents();
                    for (int i = 0; i < afterContents.length && i < blArray.length; ++i) {
                        ItemStack slotItem = afterContents[i];
                        if (!blArray[i] || slotItem == null || slotItem.getType() != material || this.pdcManager.isIdentified(slotItem)) continue;
                        this.pdcManager.setIdentified(slotItem, false);
                        this.loreManager.applyUnidentifiedLore(slotItem);
                    }
                });
            } else {
                this.pdcManager.setIdentified(itemStack, false);
                this.loreManager.applyUnidentifiedLore(itemStack);
            }
        }
    }
}

