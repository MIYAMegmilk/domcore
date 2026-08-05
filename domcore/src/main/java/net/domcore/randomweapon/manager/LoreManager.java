/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package net.domcore.randomweapon.manager;

import java.util.ArrayList;
import java.util.List;
import net.domcore.randomweapon.config.RandomWeaponConfig;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.model.WeaponQuality;
import net.domcore.randomweapon.model.WeaponStats;
import net.domcore.randomweapon.util.WeaponTypeUtil;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class LoreManager {
    private final RandomWeaponConfig config;
    private PDCManager pdcManager;

    public LoreManager(RandomWeaponConfig randomWeaponConfig) {
        this.config = randomWeaponConfig;
    }

    public void setPdcManager(PDCManager pDCManager) {
        this.pdcManager = pDCManager;
    }

    public void applyUnidentifiedLore(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            List<String> list = List.of("\u00a77---------------", "\u00a7f\u672a\u9451\u5b9a\u30a2\u30a4\u30c6\u30e0", "\u00a77\u935b\u51b6\u5c4b\u3067\u9451\u5b9a\u3057\u3066\u304f\u3060\u3055\u3044\u3002", "\u00a77---------------");
            itemMeta.setLore(list);
            itemStack.setItemMeta(itemMeta);
        }
    }

    public void applyLore(ItemStack itemStack, WeaponStats weaponStats, int n, int n2, int n3, int n4, int n5) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            // 逆コンパイラが要素型を Object に落としていたので String に戻した。
            // 宣言型が ArrayList だとラムダの引数型が元 jar と変わるため、元どおり List で受ける。
            List<String> arrayList = new ArrayList<String>();
            if (this.pdcManager != null) {
                if (this.pdcManager.isYoguire(itemStack) || this.pdcManager.isYobami(itemStack)) {
                    arrayList.add("\u00a7d\u00a7l\u3010\u30d1\u30c3\u30b7\u30d6\u52b9\u679c\u3011");
                    arrayList.add("  \u00a77\u591c\u306e\u9593\u653b\u6483\u529b\u30a2\u30c3\u30d7");
                    arrayList.add("");
                } else if (this.pdcManager.isLance(itemStack)) {
                    arrayList.add("\u00a7d\u00a7l\u3010\u30d1\u30c3\u30b7\u30d6\u52b9\u679c\u3011");
                    arrayList.add("  \u00a77\u653b\u6483\u529b: 6.0 (\u9a0e\u4e57\u6642: 8.0)");
                    arrayList.add("  \u00a77\u9a0e\u4e57\u6642\u5c04\u7a0b: +1.0");
                    arrayList.add("");
                } else if (this.pdcManager.isMetalBat(itemStack)) {
                    arrayList.add("\u00a7d\u00a7l\u3010\u30d1\u30c3\u30b7\u30d6\u52b9\u679c\u3011");
                    arrayList.add("  \u00a77\u6bb4\u3063\u305f\u76f8\u624b\u3092\u5439\u304d\u98db\u3070\u3059");
                    arrayList.add("");
                }
            }
            String string = switch (weaponStats.quality()) {
                case WeaponQuality.SSS -> "\u00a76\u00a7l";
                case WeaponQuality.SS -> "\u00a75\u00a7l";
                case WeaponQuality.S -> "\u00a75";
                case WeaponQuality.A -> "\u00a7b";
                case WeaponQuality.B -> "\u00a7a";
                default -> "\u00a77";
            };
            arrayList.add("\u00a7f\u54c1\u8cea: " + string + weaponStats.quality().getDisplayName());
            Material material = itemStack.getType();
            String string2 = WeaponTypeUtil.isWeapon(material) ? "\u8ffd\u52a0\u653b\u6483\u529b" : (WeaponTypeUtil.isArmor(material) ? "\u8ffd\u52a0\u9632\u5fa1\u529b" : (WeaponTypeUtil.isTool(material) ? "\u63a1\u6398\u52b9\u7387" : (WeaponTypeUtil.isRanged(material) ? (material == Material.BOW ? "\u5f15\u304d\u7d5e\u308a\u901f\u5ea6" : "\u30ea\u30ed\u30fc\u30c9\u901f\u5ea6") : "\u8ffd\u52a0\u6027\u80fd")));
            arrayList.add("\u00a7f" + string2 + ": \u00a7e+" + weaponStats.bonusAttackDamage());
            if (WeaponTypeUtil.isWeapon(material)) {
                arrayList.add(String.format("\u00a7f\u8ffd\u52a0\u653b\u6483\u901f\u5ea6: \u00a7e+%.2f", weaponStats.bonusAttackSpeed()));
            }
            arrayList.add("\u00a7f\u8ffd\u52a0\u8010\u4e45\u5024: \u00a7a+" + weaponStats.bonusDurability());
            if (WeaponTypeUtil.isWeapon(material) && !material.name().endsWith("_AXE")) {
                arrayList.add("");
                arrayList.add("\u00a7c\u3010\u8a0e\u4f10\u8a18\u9332\u3011");
                arrayList.add("\u00a7f \u30d7\u30ec\u30a4\u30e4\u30fc\u8a0e\u4f10\u6570: \u00a7e" + n);
                arrayList.add("\u00a7f MOB\u8a0e\u4f10\u6570: \u00a7e" + n2);
            } else if (WeaponTypeUtil.isRanged(material)) {
                arrayList.add("");
                arrayList.add("\u00a7c\u3010\u5c04\u6483\u8a18\u9332\u3011");
                arrayList.add("\u00a7f \u30d2\u30c3\u30c8\u6570: \u00a7e" + n5);
            } else if (material.name().endsWith("_PICKAXE") || material.name().endsWith("_SHOVEL")) {
                arrayList.add("");
                arrayList.add("\u00a76\u3010\u63a1\u6398\u8a18\u9332\u3011");
                arrayList.add("\u00a7f \u6398\u3063\u305f\u6570: \u00a7e" + n3);
            } else if (material.name().endsWith("_AXE")) {
                arrayList.add("");
                arrayList.add("\u00a76\u3010\u4f10\u63a1\u8a18\u9332\u3011");
                arrayList.add("\u00a7f \u4f10\u63a1\u6570: \u00a7e" + n3);
            } else if (material.name().endsWith("_HOE")) {
                arrayList.add("");
                arrayList.add("\u00a76\u3010\u8fb2\u8015\u8a18\u9332\u3011");
                arrayList.add("\u00a7f \u8015\u3057\u305f\u6570: \u00a7e" + n4);
            }
            if (!weaponStats.hasNoSpecialEffects()) {
                arrayList.add("");
                arrayList.add("\u00a76\u3010\u7279\u6b8a\u52b9\u679c\u3011");
                weaponStats.specialEffects().forEach(specialEffect -> {
                    arrayList.add("\u00a7e\u30fb" + specialEffect.getDisplayName());
                    arrayList.add("  \u00a77" + specialEffect.getDescription());
                });
            }
            itemMeta.setLore(arrayList);
            itemStack.setItemMeta(itemMeta);
        }
    }
}

