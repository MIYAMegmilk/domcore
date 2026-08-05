/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.NamespacedKey
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package net.domcore.randomweapon.util;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class NamespacedKeys {
    private final NamespacedKey statsKey;
    private final NamespacedKey identifiedKey;
    private final NamespacedKey criticalUpKey;
    private final NamespacedKey sandbagItemKey;
    private final NamespacedKey sandbagEntityKey;
    private final NamespacedKey sandbagTotalDamageKey;
    private final NamespacedKey playerKillsKey;
    private final NamespacedKey mobKillsKey;
    private final NamespacedKey brokenBlocksKey;
    private final NamespacedKey tilledBlocksKey;
    private final NamespacedKey rangedHitsKey;
    private final NamespacedKey yoguireKey;
    private final NamespacedKey yobamiKey;
    private final NamespacedKey appraiserNpcKey;
    private final NamespacedKey heavyGreataxeKey;
    private final NamespacedKey rapierKey;
    private final NamespacedKey lanceKey;
    private final NamespacedKey cypressStickKey;
    private final NamespacedKey woodenBatKey;
    private final NamespacedKey metalBatKey;
    private final NamespacedKey guardianAngelUsedKey;
    private final NamespacedKey lastCombatTimeKey;
    private final NamespacedKey shunpoCooldownKey;
    private final NamespacedKey sprintDurationKey;
    private final NamespacedKey spearKey;
    private final NamespacedKey spearSaveItemKey;
    private final NamespacedKey shopNpcKey;
    private final NamespacedKey shopItemKey;

    public NamespacedKeys(JavaPlugin javaPlugin) {
        this.statsKey = new NamespacedKey((Plugin)javaPlugin, "weapon_stats");
        this.identifiedKey = new NamespacedKey((Plugin)javaPlugin, "identified");
        this.criticalUpKey = new NamespacedKey((Plugin)javaPlugin, "critical_up");
        this.sandbagItemKey = new NamespacedKey((Plugin)javaPlugin, "sandbag_item");
        this.sandbagEntityKey = new NamespacedKey((Plugin)javaPlugin, "sandbag_entity");
        this.sandbagTotalDamageKey = new NamespacedKey((Plugin)javaPlugin, "sandbag_total_damage");
        this.playerKillsKey = new NamespacedKey((Plugin)javaPlugin, "player_kills");
        this.mobKillsKey = new NamespacedKey((Plugin)javaPlugin, "mob_kills");
        this.brokenBlocksKey = new NamespacedKey((Plugin)javaPlugin, "broken_blocks");
        this.tilledBlocksKey = new NamespacedKey((Plugin)javaPlugin, "tilled_blocks");
        this.rangedHitsKey = new NamespacedKey((Plugin)javaPlugin, "ranged_hits");
        this.yoguireKey = new NamespacedKey((Plugin)javaPlugin, "yoguire");
        this.yobamiKey = new NamespacedKey((Plugin)javaPlugin, "yobami");
        this.appraiserNpcKey = new NamespacedKey((Plugin)javaPlugin, "appraiser_npc");
        this.heavyGreataxeKey = new NamespacedKey((Plugin)javaPlugin, "heavy_greataxe");
        this.rapierKey = new NamespacedKey((Plugin)javaPlugin, "rapier");
        this.lanceKey = new NamespacedKey((Plugin)javaPlugin, "lance");
        this.cypressStickKey = new NamespacedKey((Plugin)javaPlugin, "cypress_stick");
        this.woodenBatKey = new NamespacedKey((Plugin)javaPlugin, "wooden_bat");
        this.metalBatKey = new NamespacedKey((Plugin)javaPlugin, "metal_bat");
        this.guardianAngelUsedKey = new NamespacedKey((Plugin)javaPlugin, "guardian_angel_used");
        this.lastCombatTimeKey = new NamespacedKey((Plugin)javaPlugin, "last_combat_time");
        this.shunpoCooldownKey = new NamespacedKey((Plugin)javaPlugin, "shunpo_cooldown");
        this.sprintDurationKey = new NamespacedKey((Plugin)javaPlugin, "sprint_duration");
        this.spearKey = new NamespacedKey((Plugin)javaPlugin, "spear");
        this.spearSaveItemKey = new NamespacedKey((Plugin)javaPlugin, "spear_save_item");
        this.shopNpcKey = new NamespacedKey((Plugin)javaPlugin, "shop_npc");
        this.shopItemKey = new NamespacedKey((Plugin)javaPlugin, "shop_item");
    }

    public NamespacedKey getStatsKey() {
        return this.statsKey;
    }

    public NamespacedKey getIdentifiedKey() {
        return this.identifiedKey;
    }

    public NamespacedKey getCriticalUpKey() {
        return this.criticalUpKey;
    }

    public NamespacedKey getSandbagItemKey() {
        return this.sandbagItemKey;
    }

    public NamespacedKey getSandbagEntityKey() {
        return this.sandbagEntityKey;
    }

    public NamespacedKey getSandbagTotalDamageKey() {
        return this.sandbagTotalDamageKey;
    }

    public NamespacedKey getPlayerKillsKey() {
        return this.playerKillsKey;
    }

    public NamespacedKey getMobKillsKey() {
        return this.mobKillsKey;
    }

    public NamespacedKey getBrokenBlocksKey() {
        return this.brokenBlocksKey;
    }

    public NamespacedKey getTilledBlocksKey() {
        return this.tilledBlocksKey;
    }

    public NamespacedKey getRangedHitsKey() {
        return this.rangedHitsKey;
    }

    public NamespacedKey getYoguireKey() {
        return this.yoguireKey;
    }

    public NamespacedKey getYobamiKey() {
        return this.yobamiKey;
    }

    public NamespacedKey getAppraiserNpcKey() {
        return this.appraiserNpcKey;
    }

    public NamespacedKey getHeavyGreataxeKey() {
        return this.heavyGreataxeKey;
    }

    public NamespacedKey getRapierKey() {
        return this.rapierKey;
    }

    public NamespacedKey getLanceKey() {
        return this.lanceKey;
    }

    public NamespacedKey getCypressStickKey() {
        return this.cypressStickKey;
    }

    public NamespacedKey getWoodenBatKey() {
        return this.woodenBatKey;
    }

    public NamespacedKey getMetalBatKey() {
        return this.metalBatKey;
    }

    public NamespacedKey getGuardianAngelUsedKey() {
        return this.guardianAngelUsedKey;
    }

    public NamespacedKey getLastCombatTimeKey() {
        return this.lastCombatTimeKey;
    }

    public NamespacedKey getShunpoCooldownKey() {
        return this.shunpoCooldownKey;
    }

    public NamespacedKey getSprintDurationKey() {
        return this.sprintDurationKey;
    }

    public NamespacedKey getSpearKey() {
        return this.spearKey;
    }

    public NamespacedKey getSpearSaveItemKey() {
        return this.spearSaveItemKey;
    }

    public NamespacedKey getShopNpcKey() {
        return this.shopNpcKey;
    }

    public NamespacedKey getShopItemKey() {
        return this.shopItemKey;
    }
}

