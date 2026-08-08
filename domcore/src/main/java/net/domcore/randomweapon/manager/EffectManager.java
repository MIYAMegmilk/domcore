/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 */
package net.domcore.randomweapon.manager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.domcore.randomweapon.config.RandomWeaponConfig;
import net.domcore.randomweapon.model.SpecialEffect;
import org.bukkit.Material;

public final class EffectManager {
    private final RandomWeaponConfig config;
    private final Random random = new Random();

    public EffectManager(RandomWeaponConfig randomWeaponConfig) {
        this.config = randomWeaponConfig;
    }

    public Set<SpecialEffect> rollSpecialEffects(Material material) {
        SpecialEffect specialEffect;
        HashSet<SpecialEffect> hashSet = new HashSet<SpecialEffect>();
        double d = this.config.getEffectActivationChance();
        if (this.random.nextDouble() > d) {
            return hashSet;
        }
        ArrayList<SpecialEffect> arrayList = new ArrayList<SpecialEffect>();
        String string = material.name();
        if (string.endsWith("_HELMET")) {
            arrayList.add(SpecialEffect.NIGHT_VISION);
            arrayList.add(SpecialEffect.XP_BOOST);
            arrayList.add(SpecialEffect.THERMAL_VISION);
            arrayList.add(SpecialEffect.LIFE_DETECTION);
            arrayList.add(SpecialEffect.SUFFOCATION_RESISTANCE);
            arrayList.add(SpecialEffect.FOCUS);
            arrayList.add(SpecialEffect.FIGHTING_SPIRIT);
            arrayList.add(SpecialEffect.ANTICIPATION);
            if (this.random.nextDouble() < this.config.getRarePoolChance()) {
                arrayList.add(SpecialEffect.HAWKEYE);
                arrayList.add(SpecialEffect.SIXTH_SENSE);
            }
        } else if (string.endsWith("_CHESTPLATE")) {
            arrayList.add(SpecialEffect.MAX_HEALTH);
            arrayList.add(SpecialEffect.KNOCKBACK_RESIST);
            arrayList.add(SpecialEffect.GUARDIAN_ARMOR);
            arrayList.add(SpecialEffect.HEAVY_ARMOR);
            arrayList.add(SpecialEffect.DETOX);
            arrayList.add(SpecialEffect.PLAYER_SHIELD);
            arrayList.add(SpecialEffect.CAVALRY);
            arrayList.add(SpecialEffect.SAILOR);
            arrayList.add(SpecialEffect.OUT_OF_COMBAT_REGEN);
            arrayList.add(SpecialEffect.BLESSING_ARMOR);
            arrayList.add(SpecialEffect.CURSE);
            if (this.random.nextDouble() < this.config.getRarePoolChance()) {
                arrayList.add(SpecialEffect.GUARDIAN_ANGEL);
                arrayList.add(SpecialEffect.REFLECTION);
                arrayList.add(SpecialEffect.FORTRESS);
            }
        } else if (string.endsWith("_LEGGINGS")) {
            arrayList.add(SpecialEffect.SPRINT_SPEED);
            arrayList.add(SpecialEffect.JUMP_BOOST);
            arrayList.add(SpecialEffect.EVASION);
            arrayList.add(SpecialEffect.STANCE);
            arrayList.add(SpecialEffect.COMBAT_MANEUVER);
            arrayList.add(SpecialEffect.WEB_WALKER);
            arrayList.add(SpecialEffect.ATTACK_ACCEL);
            arrayList.add(SpecialEffect.RETREAT);
            if (this.random.nextDouble() < this.config.getRarePoolChance()) {
                arrayList.add(SpecialEffect.WIND_RUNNER);
                arrayList.add(SpecialEffect.SHADOW_STEP);
                arrayList.add(SpecialEffect.GOD_SPEED);
            }
        } else if (string.endsWith("_BOOTS")) {
            arrayList.add(SpecialEffect.MOVE_SPEED);
            arrayList.add(SpecialEffect.TRAVERSAL);
            arrayList.add(SpecialEffect.FEATHER_BOOTS);
            arrayList.add(SpecialEffect.SOFT_LANDING);
            arrayList.add(SpecialEffect.FARMER_BOOTS);
            arrayList.add(SpecialEffect.FISHERMAN_BOOTS);
            if (this.random.nextDouble() < this.config.getRarePoolChance()) {
                arrayList.add(SpecialEffect.SOLAR_PACE);
                arrayList.add(SpecialEffect.SHUNPO);
                arrayList.add(SpecialEffect.GLIDE);
                arrayList.add(SpecialEffect.THUNDER_RUN);
            }
        } else if (string.endsWith("_PICKAXE")) {
            arrayList.add(SpecialEffect.XP_BOOST);
            arrayList.add(SpecialEffect.SAVING);
            arrayList.add(SpecialEffect.EXPLOSIVE_MINING);
            arrayList.add(SpecialEffect.ORE_DETECTOR);
            arrayList.add(SpecialEffect.VEIN_MINER);
        } else if (string.endsWith("_SHOVEL")) {
            arrayList.add(SpecialEffect.SAVING);
            arrayList.add(SpecialEffect.AREA_DIGGING);
            arrayList.add(SpecialEffect.GOLD_RUSH);
        } else if (string.endsWith("_AXE")) {
            arrayList.add(SpecialEffect.LIGHTNING);
            arrayList.add(SpecialEffect.SAVING);
            arrayList.add(SpecialEffect.TREE_CAPITATOR);
            arrayList.add(SpecialEffect.FRUIT_HARVEST);
            arrayList.add(SpecialEffect.SHIELD_BREAKER);
        } else if (string.endsWith("_HOE")) {
            arrayList.add(SpecialEffect.XP_BOOST);
            arrayList.add(SpecialEffect.SAVING);
            arrayList.add(SpecialEffect.ABUNDANT_HARVEST);
            arrayList.add(SpecialEffect.SEED_BACK);
            arrayList.add(SpecialEffect.AREA_HARVEST);
            arrayList.add(SpecialEffect.WET_SOIL);
            arrayList.add(SpecialEffect.HARVEST_BLESSING);
        } else if (material == Material.BOW || material == Material.CROSSBOW) {
            arrayList.add(SpecialEffect.CRITICAL_UP);
            arrayList.add(SpecialEffect.ARROW_SPEED);
            arrayList.add(SpecialEffect.SNIPER);
            arrayList.add(SpecialEffect.PIERCING_SHOT);
            arrayList.add(SpecialEffect.EXECUTION);
            arrayList.add(SpecialEffect.MULTISHOT);
            arrayList.add(SpecialEffect.ACCURACY);
            arrayList.add(SpecialEffect.LONG_RANGE);
            arrayList.add(SpecialEffect.RECOVERY);
            arrayList.add(SpecialEffect.HUNTER);
            arrayList.add(SpecialEffect.RICOCHET);
            arrayList.add(SpecialEffect.HOMING);
            arrayList.add(SpecialEffect.CHAIN_SHOT);
        } else if (material == Material.TRIDENT) {
            arrayList.add(SpecialEffect.LIFESTEAL);
            arrayList.add(SpecialEffect.LIGHTNING);
            arrayList.add(SpecialEffect.EXECUTION);
            arrayList.add(SpecialEffect.COMBO);
            arrayList.add(SpecialEffect.BACKSTAB);
            arrayList.add(SpecialEffect.TIDE);
            arrayList.add(SpecialEffect.ABYSSAL_BLESSING);
            arrayList.add(SpecialEffect.TSUNAMI);
            arrayList.add(SpecialEffect.WATER_BLADE);
            arrayList.add(SpecialEffect.POSEIDON_WRATH);
            arrayList.add(SpecialEffect.PIERCING_THROW);
            arrayList.add(SpecialEffect.WHIRLWIND_THROW);
            arrayList.add(SpecialEffect.HEAVY_THROW);
            arrayList.add(SpecialEffect.BOUNCING_THROW);
            arrayList.add(SpecialEffect.FISHERMAN_LUCK);
            arrayList.add(SpecialEffect.PIRATE_HUNTER);
        } else if (string.endsWith("_SWORD")) {
            arrayList.add(SpecialEffect.LIFESTEAL);
            arrayList.add(SpecialEffect.LIGHTNING);
            arrayList.add(SpecialEffect.EXECUTION);
            arrayList.add(SpecialEffect.PENETRATION);
            arrayList.add(SpecialEffect.BERSERK);
            arrayList.add(SpecialEffect.COMBO);
            arrayList.add(SpecialEffect.FIRST_STRIKE);
            arrayList.add(SpecialEffect.BACKSTAB);
        }
        if ((specialEffect = this.pickWeighted(arrayList)) != null) {
            hashSet.add(specialEffect);
        }
        return hashSet;
    }

    public Set<SpecialEffect> rollSpecialEffects() {
        return new HashSet<SpecialEffect>();
    }

    private SpecialEffect pickWeighted(List<SpecialEffect> list) {
        double d = 0.0;
        for (SpecialEffect specialEffect : list) {
            double d2 = this.config.getEffectWeight(specialEffect.name());
            if (!(d2 > 0.0) || Double.isNaN(d2) || Double.isInfinite(d2)) continue;
            d += d2;
        }
        if (d <= 0.0) {
            return null;
        }
        double d3 = this.random.nextDouble() * d;
        for (SpecialEffect specialEffect : list) {
            double d4 = this.config.getEffectWeight(specialEffect.name());
            if (!(d4 > 0.0) || Double.isNaN(d4) || Double.isInfinite(d4) || !((d3 -= d4) < 0.0)) continue;
            return specialEffect;
        }
        return null;
    }
}

