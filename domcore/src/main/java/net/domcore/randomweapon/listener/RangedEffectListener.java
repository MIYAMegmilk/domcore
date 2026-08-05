/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.NamespacedKey
 *  org.bukkit.Particle
 *  org.bukkit.Sound
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.entity.AbstractArrow
 *  org.bukkit.entity.Animals
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.ItemDisplay
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Projectile
 *  org.bukkit.entity.Trident
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityShootBowEvent
 *  org.bukkit.event.entity.ProjectileHitEvent
 *  org.bukkit.event.entity.ProjectileLaunchEvent
 *  org.bukkit.event.player.PlayerPickupArrowEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.persistence.PersistentDataContainer
 *  org.bukkit.persistence.PersistentDataType
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.projectiles.ProjectileSource
 *  org.bukkit.scheduler.BukkitRunnable
 *  org.bukkit.util.Transformation
 *  org.bukkit.util.Vector
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 */
package net.domcore.randomweapon.listener;

import java.util.Set;
import net.domcore.DomCorePlugin;
import net.domcore.randomweapon.listener.SpearThrowTask;
import net.domcore.randomweapon.manager.LoreManager;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.model.SpecialEffect;
import net.domcore.randomweapon.model.WeaponStats;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerPickupArrowEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class RangedEffectListener
implements Listener {
    private final PDCManager pdcManager;
    private final LoreManager loreManager;
    private final DomCorePlugin plugin;
    private final NamespacedKey homingKey;
    private final NamespacedKey ricochetKey;
    private final NamespacedKey shooterWeaponKey;

    public RangedEffectListener(PDCManager pdcManager, LoreManager loreManager, DomCorePlugin plugin) {
        this.pdcManager = pdcManager;
        this.loreManager = loreManager;
        this.plugin = plugin;
        this.homingKey = new NamespacedKey(plugin, "homing_arrow");
        this.ricochetKey = new NamespacedKey(plugin, "ricochet_arrow");
        this.shooterWeaponKey = new NamespacedKey(plugin, "shooter_weapon_uuid");
    }

    @EventHandler
    public void onShoot(EntityShootBowEvent event) {
        // CFR は instanceof パターン変数をただの代入に潰して型を壊していたので元に戻した
        if (event.getEntity() instanceof Player player) {
            ItemStack bow = event.getBow();
            if (bow != null) {
                this.pdcManager.readStats(bow).ifPresent(stats -> {
                    Entity projectile = event.getProjectile();
                    Set<SpecialEffect> effects = stats.specialEffects();
                    PersistentDataContainer pdc = projectile.getPersistentDataContainer();
                    pdc.set(this.shooterWeaponKey, PersistentDataType.STRING, stats.weaponId().toString());
                    if (effects.contains(SpecialEffect.ARROW_SPEED)) {
                        projectile.setVelocity(projectile.getVelocity().multiply(1.5));
                    }
                    if (effects.contains(SpecialEffect.CRITICAL_UP)) {
                        this.pdcManager.setCriticalUp(projectile, true);
                    }
                    if (effects.contains(SpecialEffect.ACCURACY)) {
                        Vector direction = player.getLocation().getDirection().normalize();
                        double speed = projectile.getVelocity().length();
                        projectile.setVelocity(direction.multiply(speed));
                    }
                    if (effects.contains(SpecialEffect.LONG_RANGE)) {
                        projectile.setVelocity(projectile.getVelocity().multiply(1.8));
                    }
                    if (effects.contains(SpecialEffect.HOMING)) {
                        pdc.set(this.homingKey, PersistentDataType.BYTE, (byte)1);
                        this.startHomingTask((Projectile)projectile);
                    }
                    if (effects.contains(SpecialEffect.RICOCHET)) {
                        pdc.set(this.ricochetKey, PersistentDataType.INTEGER, 1);
                    }
                    if (effects.contains(SpecialEffect.PIERCING_SHOT) && projectile instanceof AbstractArrow arrow) {
                        arrow.setPierceLevel(3);
                    }
                    if (effects.contains(SpecialEffect.MULTISHOT) && Math.random() < 0.3) {
                        new BukkitRunnable(){

                            public void run() {
                                if (player.isOnline()) {
                                    AbstractArrow extra = player.launchProjectile(AbstractArrow.class);
                                    extra.setVelocity(projectile.getVelocity().rotateAroundY(Math.toRadians((Math.random() - 0.5) * 10.0)));
                                    RangedEffectListener.this.pdcManager.setCriticalUp(extra, effects.contains(SpecialEffect.CRITICAL_UP));
                                }
                            }
                        }.runTaskLater(this.plugin, 2L);
                    }
                });
            }
        }
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        Projectile projectile = event.getEntity();
        if (projectile.getShooter() instanceof Player player) {
            // CFR は Trident / ItemStack / ProjectileSource を1つの変数に混ぜていた
            if (projectile instanceof Trident trident) {
                ItemStack spear = trident.getItem();
                if (this.pdcManager.isSpear(spear)) {
                    this.pdcManager.setSpearSaveItem(trident, spear);
                    ItemStack dummy = new ItemStack(Material.TRIDENT);
                    ItemMeta meta = dummy.getItemMeta();
                    if (meta != null) {
                        meta.setCustomModelData(Integer.valueOf(10009));
                        dummy.setItemMeta(meta);
                    }
                    trident.setItem(dummy);
                    for (Player online : Bukkit.getOnlinePlayers()) {
                        online.hideEntity(this.plugin, trident);
                    }
                    ItemDisplay display = trident.getWorld().spawn(trident.getLocation(), ItemDisplay.class);
                    display.setItemStack(spear);
                    display.setTransformation(new Transformation(new Vector3f(0.0f, 0.0f, 0.0f), new Quaternionf().rotationX((float)Math.toRadians(90.0)), new Vector3f(1.0f, 1.0f, 1.0f), new Quaternionf()));
                    new SpearThrowTask(player, spear, this.pdcManager, display, trident.getVelocity(), this.plugin).runTaskTimer(this.plugin, 1L, 1L);
                    return;
                }
            }
            ItemStack hand = player.getInventory().getItemInMainHand();
            if (hand.getType() == Material.TRIDENT) {
                this.pdcManager.readStats(hand).ifPresent(stats -> {
                    Set<SpecialEffect> effects = stats.specialEffects();
                    PersistentDataContainer pdc = projectile.getPersistentDataContainer();
                    pdc.set(this.shooterWeaponKey, PersistentDataType.STRING, stats.weaponId().toString());
                    if (effects.contains(SpecialEffect.PIERCING_THROW) && projectile instanceof AbstractArrow arrow) {
                        arrow.setPierceLevel(3);
                    }
                    if (effects.contains(SpecialEffect.HEAVY_THROW)) {
                        projectile.setVelocity(projectile.getVelocity().multiply(0.7));
                    }
                });
            }
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onProjectileDamageCount(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Projectile projectile) {
            if (projectile.getShooter() instanceof Player player) {
                PersistentDataContainer pdc = projectile.getPersistentDataContainer();
                if (pdc.has(this.shooterWeaponKey, PersistentDataType.STRING)) {
                    String weaponId = pdc.get(this.shooterWeaponKey, PersistentDataType.STRING);
                    ItemStack hand = player.getInventory().getItemInMainHand();
                    if (hand != null && !hand.getType().isAir()) {
                        this.pdcManager.readStats(hand).ifPresent(stats -> {
                            if (stats.weaponId().toString().equals(weaponId) && (hand.getType() == Material.BOW || hand.getType() == Material.CROSSBOW)) {
                                int hits = this.pdcManager.getRangedHits(hand) + 1;
                                this.pdcManager.setRangedHits(hand, hits);
                                int playerKills = this.pdcManager.getPlayerKills(hand);
                                int mobKills = this.pdcManager.getMobKills(hand);
                                int brokenBlocks = this.pdcManager.getBrokenBlocks(hand);
                                int tilledBlocks = this.pdcManager.getTilledBlocks(hand);
                                int rangedHits = this.pdcManager.getRangedHits(hand);
                                this.loreManager.applyLore(hand, stats, playerKills, mobKills, brokenBlocks, tilledBlocks, rangedHits);
                            }
                        });
                    }
                }
            }
        }
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onRangedDamageEffects(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Projectile projectile) {
            if (projectile.getShooter() instanceof Player player) {
                if (event.getEntity() instanceof LivingEntity victim) {
                    PersistentDataContainer pdc = projectile.getPersistentDataContainer();
                    if (pdc.has(this.shooterWeaponKey, PersistentDataType.STRING)) {
                        ItemStack hand = player.getInventory().getItemInMainHand();
                        if (hand != null && !hand.getType().isAir()) {
                            // CFR が別メソッド(lambda$onRangedDamageEffects$3)に切り出していた本体をラムダに戻した
                            this.pdcManager.readStats(hand).ifPresent(stats -> {
                                Set<SpecialEffect> effects = stats.specialEffects();
                                if (effects.contains(SpecialEffect.SNIPER)) {
                                    double distance = player.getLocation().distance(victim.getLocation());
                                    double bonus = Math.min(1.0, distance * 0.05);
                                    event.setDamage(event.getDamage() * (1.0 + bonus));
                                }
                                if (effects.contains(SpecialEffect.HUNTER) && victim instanceof Animals) {
                                    event.setDamage(event.getDamage() * 1.5);
                                }
                                if (effects.contains(SpecialEffect.CHAIN_SHOT)) {
                                    this.applyChainDamage(victim, event.getFinalDamage() * 0.5);
                                }
                                if (effects.contains(SpecialEffect.TSUNAMI)) {
                                    Vector knockback = victim.getLocation().toVector().subtract(player.getLocation().toVector()).setY(0.3).normalize().multiply(1.5);
                                    victim.setVelocity(knockback);
                                }
                                if (effects.contains(SpecialEffect.WHIRLWIND_THROW)) {
                                    this.applyAreaDamage(victim, event.getFinalDamage() * 0.4);
                                }
                                if (effects.contains(SpecialEffect.HEAVY_THROW)) {
                                    event.setDamage(event.getDamage() * 1.6);
                                }
                                if (effects.contains(SpecialEffect.BOUNCING_THROW)) {
                                    this.bounceProjectile(projectile, victim);
                                }
                            });
                        }
                    }
                }
            }
        }
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onSpearLand(ProjectileHitEvent event) {
        if (event.getEntity() instanceof Trident trident && this.pdcManager.hasSpearSaveItem(trident)) {
            // CFR は ItemStack を Projectile 型の変数に代入していた
            ItemStack saved = this.pdcManager.getSpearSaveItem(trident);
            if (saved != null) {
                trident.getWorld().dropItemNaturally(trident.getLocation(), saved);
            }
            trident.remove();
        }
    }

    @EventHandler
    public void onProjectileHitBlock(ProjectileHitEvent event) {
        Block block = event.getHitBlock();
        if (block != null) {
            Projectile projectile = event.getEntity();
            PersistentDataContainer pdc = projectile.getPersistentDataContainer();
            if (pdc.has(this.ricochetKey, PersistentDataType.INTEGER)) {
                int remaining = pdc.get(this.ricochetKey, PersistentDataType.INTEGER);
                if (remaining > 0) {
                    pdc.set(this.ricochetKey, PersistentDataType.INTEGER, remaining - 1);
                    BlockFace face = event.getHitBlockFace();
                    if (face != null) {
                        Vector velocity = projectile.getVelocity();
                        Vector normal = new Vector(face.getModX(), face.getModY(), face.getModZ());
                        Vector reflected = velocity.subtract(normal.multiply(2.0 * velocity.dot(normal))).multiply(0.8);
                        projectile.setVelocity(reflected);
                        projectile.getWorld().playSound(projectile.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.5f, 1.8f);
                        event.setCancelled(true);
                    }
                }
            }
        }
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onSpearPickup(PlayerPickupArrowEvent event) {
        // 元のスタックマップ上この変数は Entity 型（CFR は戻り値型 AbstractArrow で復元していた）
        Entity arrow = event.getArrow();
        if (arrow instanceof Trident trident && this.pdcManager.hasSpearSaveItem(trident)) {
            event.setCancelled(true);
            ItemStack saved = this.pdcManager.getSpearSaveItem(trident);
            if (saved != null) {
                Player player = event.getPlayer();
                if (player.getInventory().addItem(saved).isEmpty()) {
                    player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.5f);
                    this.pdcManager.clearSpearSaveItem(trident);
                    trident.remove();
                } else {
                    player.sendMessage("\u00a7\u0063\u30a4\u30f3\u30d9\u30f3\u30c8\u30ea\u304c\u6e80\u676f\u3067\u3059\u3002");
                }
            }
        }
    }

    private void startHomingTask(Projectile projectile) {
        // CFR が付けていた new BukkitRunnable(this) の引数は匿名クラスの外側インスタンスなので削除
        new BukkitRunnable(){

            public void run() {
                if (projectile.isValid() && !projectile.isOnGround()) {
                    LivingEntity target = null;
                    double closest = 8.0;
                    for (Entity nearby : projectile.getNearbyEntities(8.0, 8.0, 8.0)) {
                        if (nearby instanceof LivingEntity living) {
                            if (!(nearby instanceof Player)) {
                                double distance = projectile.getLocation().distance(nearby.getLocation());
                                if (distance < closest) {
                                    closest = distance;
                                    target = living;
                                }
                            }
                        }
                    }
                    if (target != null) {
                        // CFR がここの Vector を Entity / LivingEntity 型の変数に押し込んでいた
                        Vector current = projectile.getVelocity().normalize();
                        Vector toTarget = target.getEyeLocation().toVector().subtract(projectile.getLocation().toVector()).normalize();
                        Vector adjusted = current.add(toTarget.multiply(0.15)).normalize();
                        double speed = projectile.getVelocity().length();
                        projectile.setVelocity(adjusted.multiply(speed));
                    }
                } else {
                    this.cancel();
                }
            }
        }.runTaskTimer(this.plugin, 1L, 1L);
    }

    private void applyChainDamage(LivingEntity origin, double damage) {
        for (Entity nearby : origin.getNearbyEntities(5.0, 5.0, 5.0)) {
            if (nearby instanceof LivingEntity living) {
                if (nearby != origin && !(nearby instanceof Player)) {
                    living.damage(damage);
                    living.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, living.getLocation().add(0.0, 1.0, 0.0), 10, 0.1, 0.1, 0.1, 0.05);
                }
            }
        }
    }

    private void applyAreaDamage(LivingEntity origin, double damage) {
        for (Entity nearby : origin.getNearbyEntities(3.0, 3.0, 3.0)) {
            if (nearby instanceof LivingEntity living) {
                if (nearby != origin && !(nearby instanceof Player)) {
                    living.damage(damage);
                    living.getWorld().spawnParticle(Particle.EXPLOSION, living.getLocation(), 1, 0.0, 0.0, 0.0, 0.0);
                }
            }
        }
    }

    private void bounceProjectile(Projectile projectile, LivingEntity origin) {
        LivingEntity target = null;
        double closest = 6.0;
        for (Entity nearby : origin.getNearbyEntities(6.0, 6.0, 6.0)) {
            if (nearby instanceof LivingEntity living) {
                if (nearby != origin && !(nearby instanceof Player)) {
                    double distance = origin.getLocation().distance(nearby.getLocation());
                    if (distance < closest) {
                        closest = distance;
                        target = living;
                    }
                }
            }
        }
        if (target != null) {
            Vector direction = target.getEyeLocation().toVector().subtract(projectile.getLocation().toVector()).normalize();
            double speed = projectile.getVelocity().length();
            projectile.setVelocity(direction.multiply(speed > 0.0 ? speed : 1.5));
        }
    }
}

