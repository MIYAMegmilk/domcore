/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 */
package net.domcore.randomweapon.util;

import org.bukkit.Material;

public final class WeaponTypeUtil {
    private WeaponTypeUtil() {
    }

    public static boolean isWeapon(Material material) {
        if (material == null) {
            return false;
        }
        String string = material.name();
        return string.endsWith("_SWORD") || string.endsWith("_AXE") || material == Material.TRIDENT;
    }

    public static boolean isArmor(Material material) {
        if (material == null) {
            return false;
        }
        String string = material.name();
        return string.endsWith("_HELMET") || string.endsWith("_CHESTPLATE") || string.endsWith("_LEGGINGS") || string.endsWith("_BOOTS");
    }

    public static boolean isTool(Material material) {
        if (material == null) {
            return false;
        }
        String string = material.name();
        return string.endsWith("_PICKAXE") || string.endsWith("_SHOVEL") || string.endsWith("_HOE");
    }

    public static boolean isRanged(Material material) {
        return material == null ? false : material == Material.BOW || material == Material.CROSSBOW;
    }

    public static boolean isAppraisable(Material material) {
        return WeaponTypeUtil.isWeapon(material) || WeaponTypeUtil.isArmor(material) || WeaponTypeUtil.isTool(material) || WeaponTypeUtil.isRanged(material);
    }
}

