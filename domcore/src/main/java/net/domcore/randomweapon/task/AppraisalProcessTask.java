/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  net.kyori.adventure.text.format.NamedTextColor
 *  net.kyori.adventure.text.format.TextColor
 *  net.kyori.adventure.title.Title
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Particle
 *  org.bukkit.Sound
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.scheduler.BukkitRunnable
 */
package net.domcore.randomweapon.task;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.domcore.randomweapon.api.AppraisalEconomy;
import net.domcore.randomweapon.config.RandomWeaponConfig;
import net.domcore.randomweapon.manager.AppraisalManager;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.manager.RandomWeaponManager;
import net.domcore.randomweapon.model.SpecialEffect;
import net.domcore.randomweapon.model.WeaponQuality;
import net.domcore.randomweapon.model.WeaponStats;
import net.domcore.randomweapon.util.FireworkFactory;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public final class AppraisalProcessTask
extends BukkitRunnable {
    private static final Set<AppraisalProcessTask> ACTIVE = ConcurrentHashMap.newKeySet();
    private final Player player;
    private final ItemStack weapon;
    private final AppraisalManager appraisalManager;
    private final RandomWeaponManager weaponManager;
    private final PDCManager pdcManager;
    private final RandomWeaponConfig config;
    private final AppraisalEconomy economy;
    private final double paidCost;
    private final int maxTicks;
    private Location lastLocation;
    private boolean finished = false;
    private int ticks = 0;

    public AppraisalProcessTask(Player player, ItemStack itemStack, AppraisalManager appraisalManager, RandomWeaponManager randomWeaponManager, PDCManager pDCManager, RandomWeaponConfig randomWeaponConfig, AppraisalEconomy appraisalEconomy, double d) {
        this.economy = appraisalEconomy;
        this.paidCost = d;
        this.player = player;
        this.weapon = itemStack;
        this.appraisalManager = appraisalManager;
        this.weaponManager = randomWeaponManager;
        this.pdcManager = pDCManager;
        this.config = randomWeaponConfig;
        this.maxTicks = randomWeaponConfig.getAppraisalProcessTicks();
        this.lastLocation = player.getLocation().clone();
        ACTIVE.add(this);
    }

    public static void returnAllPending() {
        for (AppraisalProcessTask appraisalProcessTask : ACTIVE) {
            appraisalProcessTask.finish(true);
        }
        ACTIVE.clear();
    }

    public void run() {
        try {
            this.tick();
        }
        catch (RuntimeException runtimeException) {
            Bukkit.getLogger().warning("[DomCore] \u9451\u5b9a\u6f14\u51fa\u3067\u30a8\u30e9\u30fc\u304c\u767a\u751f\u3057\u305f\u305f\u3081\u4e2d\u65ad\u3057\u3066\u8fd4\u5374\u3057\u307e\u3059: " + String.valueOf(runtimeException));
            this.finish(true);
        }
    }

    private void tick() {
        if (!this.player.isOnline()) {
            this.finish(true);
        } else {
            Location location = this.lastLocation = this.player.getLocation();
            if (this.ticks < this.maxTicks) {
                if (this.ticks % 10 == 0) {
                    this.player.playSound(location, Sound.BLOCK_ANVIL_USE, 1.0f, 1.2f);
                    this.player.getWorld().spawnParticle(Particle.LAVA, location.clone().add(0.0, 1.0, 0.0), 10, 0.2, 0.2, 0.2, 0.1);
                }
                ++this.ticks;
            } else {
                WeaponStats weaponStats = this.appraisalManager.rollAppraisal(this.weapon.getType());
                this.weaponManager.applyFinalStats(this.weapon, weaponStats);
                this.player.showTitle(Title.title((Component)Component.text((String)("\u54c1\u8cea " + weaponStats.quality().getDisplayName())), (Component)Component.text((String)(weaponStats.quality() == WeaponQuality.SSS ? "\u7d20\u6674\u3089\u3057\u3044\u9038\u54c1\u3067\u3059" : "\u9451\u5b9a\u304c\u5b8c\u4e86\u3057\u307e\u3057\u305f"), (TextColor)NamedTextColor.GRAY)));
                if (this.config.isFireworkEnabled()) {
                    new FireworkFactory().spawn(this.player.getLocation(), weaponStats.quality());
                }
                if (weaponStats.quality() == WeaponQuality.SSS) {
                    Bukkit.broadcast((Component)Component.text((String)("\u00a76\u00a7l[!] \u00a7f" + this.player.getName() + " \u3055\u3093\u304c \u00a7b\u00a7lSSS\u54c1\u8cea \u00a7f\u306e\u6b66\u5668\u3092\u9451\u5b9a\u3057\u307e\u3057\u305f\uff01")));
                }
                for (SpecialEffect specialEffect : weaponStats.specialEffects()) {
                    if (!specialEffect.isRare()) continue;
                    Bukkit.broadcast((Component)Component.text((String)("\u00a7e\u00a7l[!] \u00a7f" + this.player.getName() + " \u3055\u3093\u304c\u6975\u3081\u3066\u7a00\u306a\u7279\u6b8a\u52b9\u679c\u3010\u00a7b\u00a7l" + specialEffect.getDisplayName() + "\u00a7f\u3011\u3092\u53b3\u9078\u3057\u307e\u3057\u305f\uff01")));
                }
                this.finish(false);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void finish(boolean bl) {
        if (!this.finished) {
            this.finished = true;
            ACTIVE.remove((Object)this);
            try {
                if (bl && this.paidCost > 0.0 && this.economy != null && this.economy.isEnabled() && !this.economy.deposit(this.player, this.paidCost)) {
                    Bukkit.getLogger().warning("[DomCore] \u9451\u5b9a\u306e\u4e2d\u65ad\u3067 " + this.player.getName() + " \u3078\u306e " + this.paidCost + " \u306e\u8fd4\u91d1\u306b\u5931\u6557\u3057\u307e\u3057\u305f\u3002");
                }
                // \u9006\u30b3\u30f3\u30d1\u30a4\u30e9\u304c HashMap \u6c7a\u3081\u6253\u3061\u306b\u3057\u3066\u3044\u305f\u304c\u3001\u4e09\u9805\u6f14\u7b97\u5b50\u306e\u4e00\u65b9\u306f Map.of(...)
                // \uff08\u4e0d\u5909 Map \u3067 HashMap \u3067\u306f\u306a\u3044\uff09\u3002\u5171\u901a\u306e Map \u3067\u53d7\u3051\u308b\u3002
                // \u4e2d\u8eab\u306f\u300c\u30a4\u30f3\u30d9\u30f3\u30c8\u30ea\u306b\u5165\u308a\u304d\u3089\u306a\u304b\u3063\u305f\u6b8b\u308a\u300d\u3002
                Map<Integer, ItemStack> leftover = this.player.isOnline() ? this.player.getInventory().addItem(new ItemStack[]{this.weapon}) : Map.of(0, this.weapon);
                if (leftover.isEmpty()) {
                    if (bl) {
                        this.player.sendMessage("\u00a7e\u9451\u5b9a\u3092\u4e2d\u65ad\u3057\u305f\u305f\u3081\u3001\u6b66\u5668\u3092\u672a\u9451\u5b9a\u306e\u307e\u307e\u8fd4\u5374\u3057\u307e\u3057\u305f\u3002");
                    }
                } else {
                    Location location;
                    Location location2 = location = this.player.isOnline() ? this.player.getLocation() : this.lastLocation;
                    if (location != null && location.getWorld() != null) {
                        for (ItemStack itemStack : leftover.values()) {
                            location.getWorld().dropItemNaturally(location, itemStack);
                        }
                    }
                }
            }
            finally {
                try {
                    this.cancel();
                }
                catch (IllegalStateException illegalStateException) {}
            }
        }
    }
}

