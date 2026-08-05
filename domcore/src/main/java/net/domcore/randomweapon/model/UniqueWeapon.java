/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.inventory.ItemStack
 */
package net.domcore.randomweapon.model;

import java.util.function.Function;
import net.domcore.randomweapon.manager.RandomWeaponManager;
import org.bukkit.inventory.ItemStack;

public enum UniqueWeapon {
    HINOKI("hinoki", "\u30d2\u30ce\u30ad\u306e\u68d2", 3000.0, RandomWeaponManager::createCypressStick),
    WOODEN_BAT("wooden_bat", "\u6728\u88fd\u30d0\u30c3\u30c8", 5000.0, RandomWeaponManager::createWoodenBat),
    METAL_BAT("metal_bat", "\u91d1\u5c5e\u30d0\u30c3\u30c8", 20000.0, RandomWeaponManager::createMetalBat),
    RAPIER("rapier", "\u30ec\u30a4\u30d4\u30a2", 30000.0, RandomWeaponManager::createRapier),
    SPEAR("spear", "\u30b9\u30d4\u30a2", 30000.0, RandomWeaponManager::createSpear),
    LANCE("lance", "\u30e9\u30f3\u30b9", 50000.0, RandomWeaponManager::createLance),
    JUHA("juha", "\u91cd\u7834\u306e\u65a7", 50000.0, RandomWeaponManager::createHeavyGreataxe);

    private final String id;
    private final String displayName;
    private final double defaultPrice;
    private final Function<RandomWeaponManager, ItemStack> factory;

    private UniqueWeapon(String string2, String string3, double d, Function<RandomWeaponManager, ItemStack> function) {
        this.id = string2;
        this.displayName = string3;
        this.defaultPrice = d;
        this.factory = function;
    }

    public String getId() {
        return this.id;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public double getDefaultPrice() {
        return this.defaultPrice;
    }

    public ItemStack create(RandomWeaponManager randomWeaponManager) {
        return this.factory.apply(randomWeaponManager);
    }

    public static UniqueWeapon byId(String string) {
        if (string == null) {
            return null;
        }
        for (UniqueWeapon uniqueWeapon : UniqueWeapon.values()) {
            if (!uniqueWeapon.id.equals(string)) continue;
            return uniqueWeapon;
        }
        return null;
    }
}

