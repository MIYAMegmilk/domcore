/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Material
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package net.domcore.randomweapon.manager;

import java.util.List;
import net.domcore.randomweapon.manager.PDCManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class SandbagManager {
    private final PDCManager pdcManager;

    public SandbagManager(PDCManager pDCManager) {
        this.pdcManager = pDCManager;
    }

    public ItemStack createSandbagItem() {
        ItemStack itemStack = new ItemStack(Material.ARMOR_STAND);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.displayName((Component)Component.text((String)"\u00a7a\u30b5\u30f3\u30c9\u30d0\u30c3\u30b0"));
            itemMeta.lore(List.of(Component.text((String)"\u00a77\u53f3\u30af\u30ea\u30c3\u30af\u3067\u8a2d\u7f6e"), Component.text((String)"\u00a77Sneak + \u7a7a\u624b\u53f3\u30af\u30ea\u30c3\u30af\u3067\u56de\u53ce")));
            itemStack.setItemMeta(itemMeta);
        }
        this.pdcManager.setSandbagItem(itemStack, true);
        return itemStack;
    }
}

