/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.FileConfiguration
 */
package net.domcore.randomweapon.config;

import java.util.Map;
import java.util.logging.Logger;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

public final class RandomWeaponConfig {
    private FileConfiguration config;
    private final Logger logger;

    public RandomWeaponConfig(FileConfiguration fileConfiguration, Logger logger) {
        this.config = fileConfiguration;
        this.logger = logger;
    }

    public double getAppraisalCost() {
        return this.config.getDouble("appraisal.cost", 5000.0);
    }

    public int getAppraisalProcessTicks() {
        return (int)(this.config.getDouble("appraisal.process-time", 2.0) * 20.0);
    }

    public boolean isEconomyRequired() {
        return this.config.getBoolean("appraisal.require-economy", true);
    }

    public boolean isFireworkEnabled() {
        return this.config.getBoolean("appraisal.firework-enabled", true);
    }

    public double getQualityProbability(String string) {
        return this.config.getDouble("quality-probabilities." + string, 0.0);
    }

    private double getDoubleFromPath(String string, String string2, double d) {
        double d2;
        Map map;
        Object v;
        Object object = this.config.get(string);
        if (object instanceof ConfigurationSection) {
            ConfigurationSection configurationSection = (ConfigurationSection)object;
            return configurationSection.getDouble(string2, d);
        }
        if (object instanceof Map && (v = (map = (Map)object).get(string2)) instanceof Number) {
            Number number = (Number)v;
            d2 = number.doubleValue();
        } else {
            d2 = d;
        }
        return d2;
    }

    private int getIntFromPath(String string, String string2, int n) {
        int n2;
        Map map;
        Object v;
        Object object = this.config.get(string);
        if (object instanceof ConfigurationSection) {
            ConfigurationSection configurationSection = (ConfigurationSection)object;
            return configurationSection.getInt(string2, n);
        }
        if (object instanceof Map && (v = (map = (Map)object).get(string2)) instanceof Number) {
            Number number = (Number)v;
            n2 = number.intValue();
        } else {
            n2 = n;
        }
        return n2;
    }

    public int getArmorDefenseMin(String string) {
        return this.getIntFromPath("armor-settings.defense." + string, "min", 0);
    }

    public int getArmorDefenseMax(String string) {
        return this.getIntFromPath("armor-settings.defense." + string, "max", 0);
    }

    public int getToolMiningSpeedMin(String string) {
        return this.getIntFromPath("tool-settings.mining-speed." + string, "min", 0);
    }

    public int getToolMiningSpeedMax(String string) {
        return this.getIntFromPath("tool-settings.mining-speed." + string, "max", 0);
    }

    public int getRangedSpeedMin(Material material, String string) {
        String string2 = material == Material.BOW ? "bow-draw" : "crossbow-reload";
        return this.getIntFromPath("ranged-settings." + string2 + "." + string, "min", 0);
    }

    public int getRangedSpeedMax(Material material, String string) {
        String string2 = material == Material.BOW ? "bow-draw" : "crossbow-reload";
        return this.getIntFromPath("ranged-settings." + string2 + "." + string, "max", 0);
    }

    public int getAttackDamageMin(Material material, String string) {
        String string2 = "attack-damage-settings." + material.name() + "." + string;
        if (!this.config.contains(string2)) {
            string2 = "attack-damage-settings.DEFAULT." + string;
        }
        return this.getIntFromPath(string2, "min", 0);
    }

    public int getAttackDamageMax(Material material, String string) {
        String string2 = "attack-damage-settings." + material.name() + "." + string;
        if (!this.config.contains(string2)) {
            string2 = "attack-damage-settings.DEFAULT." + string;
        }
        return this.getIntFromPath(string2, "max", 0);
    }

    public double getAttackSpeedMin(Material material, String string) {
        String string2 = "attack-speed-settings." + material.name() + "." + string;
        if (!this.config.contains(string2)) {
            string2 = "attack-speed-settings.DEFAULT." + string;
        }
        return this.getDoubleFromPath(string2, "min", 0.0);
    }

    public double getAttackSpeedMax(Material material, String string) {
        String string2 = "attack-speed-settings." + material.name() + "." + string;
        if (!this.config.contains(string2)) {
            string2 = "attack-speed-settings.DEFAULT." + string;
        }
        return this.getDoubleFromPath(string2, "max", 0.0);
    }

    public int getDurabilityMin(Material material, String string) {
        String string2 = "durability-settings." + material.name() + "." + string;
        if (!this.config.contains(string2)) {
            string2 = "durability-settings.DEFAULT." + string;
        }
        return this.getIntFromPath(string2, "min", 0);
    }

    public int getDurabilityMax(Material material, String string) {
        String string2 = "durability-settings." + material.name() + "." + string;
        if (!this.config.contains(string2)) {
            string2 = "durability-settings.DEFAULT." + string;
        }
        return this.getIntFromPath(string2, "max", 0);
    }

    public double getEffectActivationChance() {
        return this.config.getDouble("special-effects.activation-chance", 0.2);
    }

    public double getRarePoolChance() {
        return this.config.getDouble("special-effects.rare-pool-chance", 0.15);
    }

    public double getEffectWeight(String string) {
        return this.config.getDouble("special-effects.weights." + string, 1.0);
    }

    public int getVeinMinerMaxBlocks() {
        return Math.max(1, this.config.getInt("bulk-break.vein-miner-max-blocks", 64));
    }

    public int getTreeCapitatorMaxBlocks() {
        return Math.max(1, this.config.getInt("bulk-break.tree-capitator-max-blocks", 150));
    }

    public boolean isWeaponShopEnabled() {
        return this.config.getBoolean("weapon-shop.enabled", true);
    }

    public double getShopPrice(String string, double d) {
        return this.config.getDouble("weapon-shop.prices." + string, d);
    }

    public void reload(FileConfiguration fileConfiguration) {
        this.config = fileConfiguration;
    }
}

