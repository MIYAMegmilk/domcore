/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.Particle
 *  org.bukkit.Sound
 *  org.bukkit.attribute.Attribute
 *  org.bukkit.entity.AbstractArrow
 *  org.bukkit.entity.AbstractHorse
 *  org.bukkit.entity.Boat
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Projectile
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 *  org.bukkit.util.Vector
 */
package net.domcore.randomweapon.listener;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.domcore.randomweapon.config.RandomWeaponConfig;
import net.domcore.randomweapon.manager.EffectManager;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.model.SpecialEffect;
import net.domcore.randomweapon.model.WeaponStats;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public final class DamageListener
implements Listener {
    private final PDCManager pdcManager;
    private final EffectManager effectManager;
    private final RandomWeaponConfig config;
    private final Map<UUID, ComboData> comboMap = new HashMap<UUID, ComboData>();

    public DamageListener(PDCManager pDCManager, EffectManager effectManager, RandomWeaponConfig randomWeaponConfig) {
        this.pdcManager = pDCManager;
        this.effectManager = effectManager;
        this.config = randomWeaponConfig;
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onWeaponAttack(EntityDamageByEntityEvent entityDamageByEntityEvent) {
        if (this.pdcManager.isSandbagEntity(entityDamageByEntityEvent.getEntity())) {
            double d = entityDamageByEntityEvent.getFinalDamage();
            this.pdcManager.addSandbagDamage(entityDamageByEntityEvent.getEntity(), d);
            this.pdcManager.displayDamage(entityDamageByEntityEvent.getEntity(), d);
            entityDamageByEntityEvent.setCancelled(true);
        } else {
            // CFR は矢(AbstractArrow)・攻撃者(Player)・被弾者(LivingEntity)・武器(ItemStack)を
            // 同じローカル変数スロットにまとめてしまっていたので、バイトコードの通りに分離した
            if (entityDamageByEntityEvent.getDamager() instanceof AbstractArrow abstractArrow && this.pdcManager.hasCriticalUp(abstractArrow) && Math.random() < 0.3) {
                entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 1.5);
                abstractArrow.getWorld().spawnParticle(Particle.CRIT, abstractArrow.getLocation(), 15, 0.2, 0.2, 0.2, 0.1);
                abstractArrow.getWorld().playSound(abstractArrow.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 1.0f);
            }
            if (entityDamageByEntityEvent.getDamager() instanceof Player attacker) {
                this.pdcManager.setLastCombatTime(attacker, System.currentTimeMillis());
                if (entityDamageByEntityEvent.getEntity() instanceof LivingEntity target) {
                    if (target instanceof Player targetPlayer) {
                        this.pdcManager.setLastCombatTime(targetPlayer, System.currentTimeMillis());
                    }
                    ItemStack weapon = attacker.getInventory().getItemInMainHand();
                    if (weapon != null && !weapon.getType().isAir()) {
                        if (this.pdcManager.isYoguire(weapon) || this.pdcManager.isYobami(weapon)) {
                            long time = attacker.getWorld().getTime();
                            if (time >= 13000L && time <= 23000L) {
                                entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 1.2);
                                target.getWorld().spawnParticle(Particle.PORTAL, target.getLocation().add(0.0, 1.0, 0.0), 15, 0.2, 0.2, 0.2, 0.1);
                            }
                        }
                        if (this.pdcManager.isRapier(weapon) && Math.random() < 0.3) {
                            entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 1.5);
                            target.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0.0, 1.0, 0.0), 10, 0.2, 0.2, 0.2, 0.1);
                            target.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 1.2f);
                        }
                        if (this.pdcManager.isLance(weapon) && attacker.isInsideVehicle() && attacker.getVehicle() instanceof AbstractHorse) {
                            entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() + 2.0);
                        }
                        if (this.pdcManager.isMetalBat(weapon)) {
                            Vector knockback = target.getLocation().toVector().subtract(attacker.getLocation().toVector()).setY(0.3).normalize().multiply(1.5);
                            target.setVelocity(knockback);
                            target.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_STRONG, 1.0f, 1.0f);
                        }
                        if (this.pdcManager.isSpear(weapon)) {
                            double distance = attacker.getLocation().distance(target.getLocation());
                            double bonus = 0.0;
                            if (distance > 1.0) {
                                double ratio = Math.min(3.0, distance - 1.0) / 3.0;
                                bonus = 6.0 * ratio;
                            }
                            entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() + bonus);
                        }
                        Optional<WeaponStats> optional = this.pdcManager.readStats(weapon);
                        if (!optional.isEmpty()) {
                            WeaponStats weaponStats = optional.get();
                            if (weaponStats.specialEffects().contains(SpecialEffect.LIFESTEAL)) {
                                this.applyLifesteal(attacker, entityDamageByEntityEvent.getFinalDamage());
                            }
                            if (weaponStats.specialEffects().contains(SpecialEffect.LIGHTNING)) {
                                this.applyLightning(target);
                            }
                            if (weaponStats.specialEffects().contains(SpecialEffect.EXECUTION) && target.getAttribute(Attribute.MAX_HEALTH) != null) {
                                double maxHealth = target.getAttribute(Attribute.MAX_HEALTH).getValue();
                                double health = target.getHealth();
                                if (health / maxHealth <= 0.3) {
                                    entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 1.3);
                                }
                            }
                            if (weaponStats.specialEffects().contains(SpecialEffect.PENETRATION) && target.getAttribute(Attribute.ARMOR) != null) {
                                double armor = target.getAttribute(Attribute.ARMOR).getValue();
                                if (armor > 0.0) {
                                    double ignored = armor * 0.3;
                                    double multiplier = 1.0 + ignored * 0.04;
                                    entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * multiplier);
                                }
                            }
                            if (weaponStats.specialEffects().contains(SpecialEffect.BERSERK) && attacker.getAttribute(Attribute.MAX_HEALTH) != null) {
                                double maxHealth = attacker.getAttribute(Attribute.MAX_HEALTH).getValue();
                                double health = attacker.getHealth();
                                double ratio = health / maxHealth;
                                double bonus = 0.5 * (1.0 - ratio);
                                entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * (1.0 + bonus));
                            }
                            if (weaponStats.specialEffects().contains(SpecialEffect.COMBO)) {
                                long now = System.currentTimeMillis();
                                ComboData comboData = this.comboMap.get(attacker.getUniqueId());
                                int count = 1;
                                if (comboData != null && now - comboData.lastTime() < 3000L) {
                                    count = Math.min(10, comboData.count() + 1);
                                }
                                this.comboMap.put(attacker.getUniqueId(), new ComboData(count, now));
                                double bonus = 0.04 * (double)count;
                                entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * (1.0 + bonus));
                            }
                            if (weaponStats.specialEffects().contains(SpecialEffect.FIRST_STRIKE) && target.getAttribute(Attribute.MAX_HEALTH) != null) {
                                double maxHealth = target.getAttribute(Attribute.MAX_HEALTH).getValue();
                                double health = target.getHealth();
                                if (health >= maxHealth - 0.01) {
                                    entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 1.4);
                                }
                            }
                            if (weaponStats.specialEffects().contains(SpecialEffect.BACKSTAB)) {
                                // 攻撃者の向きと被弾者の向きの内積。CFR は後者を Player 型に潰していた
                                Vector attackerDirection = attacker.getLocation().getDirection().setY(0).normalize();
                                Vector targetDirection = target.getLocation().getDirection().setY(0).normalize();
                                double dot = attackerDirection.dot(targetDirection);
                                if (dot > 0.7) {
                                    entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 1.3);
                                }
                            }
                            if (weaponStats.specialEffects().contains(SpecialEffect.SHIELD_BREAKER)) {
                                boolean blocking = false;
                                if (target instanceof Player blockingPlayer && blockingPlayer.isBlocking()) {
                                    blocking = true;
                                }
                                if (target.getEquipment() != null) {
                                    // CFR はこのオフハンドの ItemStack も Player 型に潰していた
                                    ItemStack offHand = target.getEquipment().getItemInOffHand();
                                    if (offHand != null && offHand.getType() == Material.SHIELD) {
                                        blocking = true;
                                    }
                                }
                                if (blocking) {
                                    entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 1.2);
                                    if (target instanceof Player shieldPlayer) {
                                        shieldPlayer.setCooldown(Material.SHIELD, 50);
                                        shieldPlayer.getWorld().playSound(shieldPlayer.getLocation(), Sound.ITEM_SHIELD_BREAK, 1.0f, 0.8f);
                                    }
                                }
                            }
                            if (weaponStats.specialEffects().contains(SpecialEffect.ABYSSAL_BLESSING) && attacker.getEyeLocation().getBlock().getType() == Material.WATER) {
                                entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 1.4);
                            }
                            if (weaponStats.specialEffects().contains(SpecialEffect.WATER_BLADE) && target.getEyeLocation().getBlock().getType() == Material.WATER) {
                                entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 1.4);
                            }
                            if (weaponStats.specialEffects().contains(SpecialEffect.POSEIDON_WRATH) && (attacker.getWorld().hasStorm() || attacker.getEyeLocation().getBlock().getType() == Material.WATER)) {
                                entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 1.5);
                            }
                            if (weaponStats.specialEffects().contains(SpecialEffect.PIRATE_HUNTER)) {
                                String typeName = target.getType().name();
                                if (typeName.contains("GUARDIAN") || typeName.contains("DROWNED") || typeName.contains("COD") || typeName.contains("SALMON") || typeName.contains("PUFFERFISH") || typeName.contains("SQUID") || typeName.contains("GLOW_SQUID")) {
                                    entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 1.5);
                                }
                            }
                            if (weaponStats.specialEffects().contains(SpecialEffect.ATTACK_ACCEL)) {
                                attacker.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 0, false, false, true));
                            }
                        }
                    }
                }
            }
        }
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onEntityDamage(EntityDamageEvent entityDamageEvent) {
        // ヘルメット・チェストプレート・ブーツはいずれも ItemStack。
        // CFR が被弾者の Entity 変数と同じスロットにまとめていたので分離した
        if (entityDamageEvent.getEntity() instanceof Player player) {
            ItemStack helmet = player.getInventory().getHelmet();
            if (helmet != null) {
                this.pdcManager.readStats(helmet).ifPresent(weaponStats -> {
                    if (weaponStats.specialEffects().contains(SpecialEffect.SUFFOCATION_RESISTANCE) && entityDamageEvent.getCause() == EntityDamageEvent.DamageCause.SUFFOCATION) {
                        entityDamageEvent.setDamage(entityDamageEvent.getDamage() * 0.5);
                    }
                });
            }
            ItemStack chestplate = player.getInventory().getChestplate();
            if (chestplate != null) {
                this.pdcManager.readStats(chestplate).ifPresent(weaponStats -> {
                    if (weaponStats.specialEffects().contains(SpecialEffect.GUARDIAN_ANGEL)) {
                        double d = entityDamageEvent.getFinalDamage();
                        if (player.getHealth() - d <= 0.0 && !this.pdcManager.hasUsedGuardianAngel((Entity)player)) {
                            entityDamageEvent.setCancelled(true);
                            player.setHealth(1.0);
                            this.pdcManager.setUsedGuardianAngel((Entity)player, true);
                            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 60, 4, false, false, true));
                            player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation(), 30, 0.5, 0.5, 0.5, 0.1);
                            player.getWorld().playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 1.0f, 1.0f);
                            player.sendMessage("\u00a7e\u00a7l[!] \u5b88\u8b77\u5929\u4f7f\u304c\u3042\u306a\u305f\u3092\u81f4\u547d\u50b7\u304b\u3089\u6551\u3044\u307e\u3057\u305f\uff01");
                        }
                    }
                });
            }
            ItemStack boots = player.getInventory().getBoots();
            if (boots != null) {
                this.pdcManager.readStats(boots).ifPresent(weaponStats -> {
                    if (weaponStats.specialEffects().contains(SpecialEffect.SOFT_LANDING) && entityDamageEvent.getCause() == EntityDamageEvent.DamageCause.FALL) {
                        entityDamageEvent.setDamage(entityDamageEvent.getDamage() * 0.5);
                    }
                });
            }
        }
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onCombatDamageTaken(EntityDamageByEntityEvent entityDamageByEntityEvent) {
        // 防具はいずれも ItemStack。CFR が被弾者の Entity 変数と同じスロットにまとめていたので分離した
        if (entityDamageByEntityEvent.getEntity() instanceof Player player) {
            this.pdcManager.setLastCombatTime(player, System.currentTimeMillis());
            ItemStack helmet = player.getInventory().getHelmet();
            if (helmet != null) {
                this.pdcManager.readStats(helmet).ifPresent(weaponStats -> {
                    Set<SpecialEffect> set = weaponStats.specialEffects();
                    if (set.contains(SpecialEffect.ANTICIPATION) && (entityDamageByEntityEvent.getDamager() instanceof AbstractArrow || entityDamageByEntityEvent.getDamager() instanceof Projectile)) {
                        entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 0.7);
                    }
                    if (set.contains(SpecialEffect.FIGHTING_SPIRIT)) {
                        double maxHealth = player.getAttribute(Attribute.MAX_HEALTH).getValue();
                        if (player.getHealth() / maxHealth <= 0.3) {
                            entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 0.75);
                        }
                    }
                });
            }
            ItemStack chestplate = player.getInventory().getChestplate();
            if (chestplate != null) {
                this.pdcManager.readStats(chestplate).ifPresent(weaponStats -> {
                    Set<SpecialEffect> set = weaponStats.specialEffects();
                    if (set.contains(SpecialEffect.GUARDIAN_ARMOR)) {
                        double maxHealth = player.getAttribute(Attribute.MAX_HEALTH).getValue();
                        if (player.getHealth() >= maxHealth) {
                            entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 0.7);
                        }
                    }
                    if (set.contains(SpecialEffect.PLAYER_SHIELD) && entityDamageByEntityEvent.getDamager() instanceof Player) {
                        entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 0.8);
                    }
                    if (set.contains(SpecialEffect.CAVALRY) && player.isInsideVehicle() && player.getVehicle() instanceof AbstractHorse) {
                        entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 0.75);
                    }
                    if (set.contains(SpecialEffect.SAILOR) && player.isInsideVehicle() && player.getVehicle() instanceof Boat) {
                        entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 0.75);
                    }
                    if (set.contains(SpecialEffect.FORTRESS)) {
                        double maxHealth = player.getAttribute(Attribute.MAX_HEALTH).getValue();
                        if (player.getHealth() / maxHealth <= 0.5) {
                            entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 0.5);
                        }
                    }
                    if (set.contains(SpecialEffect.REFLECTION) && Math.random() < 0.05 && entityDamageByEntityEvent.getDamager() instanceof LivingEntity damager) {
                        damager.damage(entityDamageByEntityEvent.getFinalDamage());
                        damager.getWorld().spawnParticle(Particle.CRIT, damager.getLocation().add(0.0, 1.0, 0.0), 10, 0.1, 0.1, 0.1, 0.1);
                    }
                });
            }
            ItemStack leggings = player.getInventory().getLeggings();
            if (leggings != null) {
                this.pdcManager.readStats(leggings).ifPresent(weaponStats -> {
                    Set<SpecialEffect> set = weaponStats.specialEffects();
                    if (set.contains(SpecialEffect.EVASION)) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 0, false, false, true));
                    }
                });
            }
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent playerDeathEvent) {
        Player player = playerDeathEvent.getEntity();
        this.pdcManager.setUsedGuardianAngel((Entity)player, false);
    }

    private void applyLifesteal(Player player, double d) {
        double d2 = 0.03;
        double d3 = d * d2;
        if (d3 > 0.0) {
            double d4 = player.getAttribute(Attribute.MAX_HEALTH).getValue();
            double d5 = player.getHealth();
            player.setHealth(Math.min(d4, d5 + d3));
        }
    }

    private void applyLightning(LivingEntity livingEntity) {
        double d = 0.02;
        if (Math.random() < d) {
            livingEntity.getWorld().strikeLightningEffect(livingEntity.getLocation());
            livingEntity.damage(2.0);
        }
    }

    private record ComboData(int count, long lastTime) {
    }
}

