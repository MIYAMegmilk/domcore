/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 */
package net.domcore.randomweapon.manager;

import java.util.Random;
import net.domcore.randomweapon.config.RandomWeaponConfig;
import net.domcore.randomweapon.model.WeaponQuality;
import org.bukkit.Material;

public final class StatManager {
    private final RandomWeaponConfig config;
    private final Random random = new Random();

    public StatManager(RandomWeaponConfig randomWeaponConfig) {
        this.config = randomWeaponConfig;
    }

    public int rollBonusAttackDamage(Material material, WeaponQuality weaponQuality) {
        return this.getRandomInRange(this.config.getAttackDamageMin(material, weaponQuality.name()), this.config.getAttackDamageMax(material, weaponQuality.name()));
    }

    public double rollBonusAttackSpeed(Material material, WeaponQuality weaponQuality) {
        return this.getRandomDoubleInRange(this.config.getAttackSpeedMin(material, weaponQuality.name()), this.config.getAttackSpeedMax(material, weaponQuality.name()));
    }

    public int rollArmorDefense(WeaponQuality weaponQuality) {
        return this.getRandomInRange(this.config.getArmorDefenseMin(weaponQuality.name()), this.config.getArmorDefenseMax(weaponQuality.name()));
    }

    public int rollToolMiningSpeed(WeaponQuality weaponQuality) {
        return this.getRandomInRange(this.config.getToolMiningSpeedMin(weaponQuality.name()), this.config.getToolMiningSpeedMax(weaponQuality.name()));
    }

    public int rollRangedSpeed(Material material, WeaponQuality weaponQuality) {
        return this.getRandomInRange(this.config.getRangedSpeedMin(material, weaponQuality.name()), this.config.getRangedSpeedMax(material, weaponQuality.name()));
    }

    public int rollBonusDurability(Material material, WeaponQuality weaponQuality) {
        return this.getRandomInRange(this.config.getDurabilityMin(material, weaponQuality.name()), this.config.getDurabilityMax(material, weaponQuality.name()));
    }

    private int getRandomInRange(int n, int n2) {
        int n3 = Math.min(n, n2);
        int n4 = Math.max(n, n2);
        int n5 = n4 - n3;
        return n5 <= 0 ? n3 : n3 + this.random.nextInt(n5 + 1);
    }

    private double getRandomDoubleInRange(double d, double d2) {
        double d3 = Math.min(d, d2);
        double d4 = Math.max(d, d2);
        double d5 = d4 - d3;
        return d5 <= 0.0 ? d3 : d3 + this.random.nextDouble() * d5;
    }
}

