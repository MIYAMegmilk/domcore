/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryHolder
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package net.domcore.randomweapon.gui;

import java.util.List;
import net.domcore.randomweapon.gui.AppraisalInventoryHolder;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class AppraisalInventory {
    public static final int SLOT_WEAPON = 13;
    public static final int SLOT_NORMAL = 19;
    public static final int SLOT_SKIP = 22;
    public static final int SLOT_OP = 16;
    public static final int SLOT_CANCEL = 25;

    public Inventory create(boolean opAllowed) {
        Inventory inventory = Bukkit.createInventory((InventoryHolder)new AppraisalInventoryHolder(), (int)27, (Component)Component.text((String)"\u6b66\u5668\u9451\u5b9a\u53f0"));
        ItemStack itemStack = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 27; ++i) {
            inventory.setItem(i, itemStack);
        }
        inventory.setItem(13, new ItemStack(Material.AIR));
        inventory.setItem(19, this.createItem(Material.LIME_STAINED_GLASS_PANE, "\u00a7a\u00a7l\u901a\u5e38\u9451\u5b9a \u00a77(\u6f14\u51fa\u3042\u308a)", List.of("\u00a772\u79d2\u9593\u306e\u6f14\u51fa\u3092\u884c\u3044\u307e\u3059\u3002")));
        inventory.setItem(22, this.createItem(Material.YELLOW_STAINED_GLASS_PANE, "\u00a76\u00a7l\u5373\u6642\u9451\u5b9a \u00a77(\u30b9\u30ad\u30c3\u30d7)", List.of("\u00a77\u6f14\u51fa\u3092\u98db\u3070\u3057\u3066\u3059\u3050\u306b\u7d50\u679c\u3092\u51fa\u3057\u307e\u3059\u3002")));
        inventory.setItem(25, this.createItem(Material.RED_STAINED_GLASS_PANE, "\u00a7c\u00a7l\u30ad\u30e3\u30f3\u30bb\u30eb", List.of("\u00a77\u9451\u5b9a\u3092\u3084\u3081\u3066\u6b66\u5668\u3092\u8fd4\u5374\u3057\u307e\u3059\u3002")));
        if (opAllowed) {
            // OP \u5c02\u7528\u30dc\u30bf\u30f3\u3002\u6a29\u9650\u304c\u7121\u3044\u30d7\u30ec\u30a4\u30e4\u30fc\u306b\u306f\u7070\u8272\u30ac\u30e9\u30b9\u677f\u306e\u307e\u307e\u306b\u3059\u308b\u3002
            inventory.setItem(SLOT_OP, this.createItem(Material.NETHER_STAR, "\u00a7c\u00a7l\u2605 OP\u9451\u5b9a\uff08\u81ea\u7531\u6307\u5b9a\uff09", List.of("\u00a77\u54c1\u8cea\u30fb\u500b\u4f53\u5024\u30fb\u7279\u6b8a\u52b9\u679c\u3092", "\u00a77\u81ea\u5206\u3067\u6307\u5b9a\u3057\u3066\u5373\u6642\u9451\u5b9a\u3057\u307e\u3059\u3002", "\u00a77(OP\u5c02\u7528)")));
        }
        return inventory;
    }

    private ItemStack createItem(Material material, String string) {
        return this.createItem(material, string, List.of());
    }

    private ItemStack createItem(Material material, String string, List<String> list) {
        ItemStack itemStack = new ItemStack(material);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setDisplayName(string);
            itemMeta.setLore(list);
            itemStack.setItemMeta(itemMeta);
        }
        return itemStack;
    }

    public void open(Player player) {
        player.openInventory(this.create(player.hasPermission("domcore.admin")));
    }
}

