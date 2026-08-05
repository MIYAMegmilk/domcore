/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  net.kyori.adventure.text.TextComponent
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryHolder
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package net.domcore.randomweapon.gui;

import java.util.ArrayList;
import net.domcore.randomweapon.config.RandomWeaponConfig;
import net.domcore.randomweapon.gui.WeaponShopInventoryHolder;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.manager.RandomWeaponManager;
import net.domcore.randomweapon.model.UniqueWeapon;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class WeaponShopInventory {
    public static final int SIZE = 27;
    private static final int[] SLOTS = new int[]{10, 11, 12, 13, 14, 15, 16};
    private final RandomWeaponManager weaponManager;
    private final RandomWeaponConfig config;
    private final PDCManager pdcManager;

    public WeaponShopInventory(RandomWeaponManager randomWeaponManager, RandomWeaponConfig randomWeaponConfig, PDCManager pDCManager) {
        this.weaponManager = randomWeaponManager;
        this.config = randomWeaponConfig;
        this.pdcManager = pDCManager;
    }

    public Inventory create() {
        int n;
        WeaponShopInventoryHolder weaponShopInventoryHolder = new WeaponShopInventoryHolder();
        Inventory inventory = Bukkit.createInventory((InventoryHolder)weaponShopInventoryHolder, (int)27, (Component)Component.text((String)"\u00a76\u6b66\u5668\u5546\u4eba"));
        weaponShopInventoryHolder.setInventory(inventory);
        ItemStack itemStack = this.createFiller();
        for (n = 0; n < 27; ++n) {
            inventory.setItem(n, itemStack);
        }
        n = 0;
        for (UniqueWeapon uniqueWeapon : UniqueWeapon.values()) {
            double d;
            if (n >= SLOTS.length || !((d = this.config.getShopPrice(uniqueWeapon.getId(), uniqueWeapon.getDefaultPrice())) > 0.0)) continue;
            inventory.setItem(SLOTS[n], this.createDisplayItem(uniqueWeapon, d));
            ++n;
        }
        return inventory;
    }

    private ItemStack createDisplayItem(UniqueWeapon uniqueWeapon, double d) {
        ItemStack itemStack = uniqueWeapon.create(this.weaponManager);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            // ItemMeta#lore() は List<Component> を返す。逆コンパイラが要素型を TextComponent に
            // 狭めていたため、そのままでは既存 lore をコピーできない。Component に戻した。
            ArrayList<Component> arrayList = itemMeta.lore() != null ? new ArrayList<Component>(itemMeta.lore()) : new ArrayList<Component>();
            arrayList.add(Component.text((String)""));
            arrayList.add(Component.text((String)("\u00a7e\u4fa1\u683c: \u00a7f" + String.format("%,d", (long)d) + "\u5186")));
            arrayList.add(Component.text((String)"\u00a77\u30af\u30ea\u30c3\u30af\u3067\u8cfc\u5165"));
            itemMeta.lore(arrayList);
            itemStack.setItemMeta(itemMeta);
        }
        this.pdcManager.setShopItemId(itemStack, uniqueWeapon.getId());
        return itemStack;
    }

    private ItemStack createFiller() {
        ItemStack itemStack = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.displayName((Component)Component.text((String)" "));
            itemStack.setItemMeta(itemMeta);
        }
        return itemStack;
    }

    public void open(Player player) {
        player.openInventory(this.create());
    }
}

