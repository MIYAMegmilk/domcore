/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.key.Key
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Material
 *  org.bukkit.NamespacedKey
 *  org.bukkit.Particle
 *  org.bukkit.Sound
 *  org.bukkit.attribute.Attribute
 *  org.bukkit.attribute.AttributeInstance
 *  org.bukkit.attribute.AttributeModifier
 *  org.bukkit.attribute.AttributeModifier$Operation
 *  org.bukkit.block.Block
 *  org.bukkit.entity.AbstractHorse
 *  org.bukkit.entity.Boat
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerExpChangeEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 *  org.bukkit.util.Vector
 */
package net.domcore.randomweapon.listener;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.manager.RandomWeaponManager;
import net.domcore.randomweapon.model.SpecialEffect;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public final class ArmorEffectListener
implements Listener {
    private final PDCManager pdcManager;
    private final RandomWeaponManager randomWeaponManager;

    public ArmorEffectListener(PDCManager pDCManager, RandomWeaponManager randomWeaponManager) {
        this.pdcManager = pDCManager;
        this.randomWeaponManager = randomWeaponManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent playerJoinEvent) {
        // onMove は AFK 中やログイン直後には飛ばないので、参加時にも一度だけ作り直す
        this.migrateEquipment(playerJoinEvent.getPlayer());
    }

    @EventHandler
    public void onMove(PlayerMoveEvent playerMoveEvent) {
        Player player = playerMoveEvent.getPlayer();
        if (player.getTicksLived() % 20 == 0) {
            AttributeInstance attributeInstance;
            ItemStack itemStack;
            ItemStack itemStack2;
            ItemStack itemStack3;
            ItemStack itemStack4;
            this.migrateEquipment(player);
            ItemStack itemStack5 = player.getInventory().getHelmet();
            if (itemStack5 != null) {
                this.pdcManager.readStats(itemStack5).ifPresent(weaponStats -> {
                    if (weaponStats.specialEffects().contains((Object)SpecialEffect.NIGHT_VISION)) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 400, 0, false, false, true));
                    }
                    StringBuilder stringBuilder = new StringBuilder();
                    if (weaponStats.specialEffects().contains((Object)SpecialEffect.THERMAL_VISION) && this.checkThermalVision(player)) {
                        stringBuilder.append("\u00a7c\u00a7l[\u71b1\u6e90\u63a5\u8fd1\u8b66\u544a] ");
                    }
                    if (weaponStats.specialEffects().contains((Object)SpecialEffect.LIFE_DETECTION)) {
                        int n = this.getNearbyPlayersCount(player);
                        stringBuilder.append("\u00a7b\u00a7l[\u751f\u547d\u691c\u51fa: ").append(n).append("\u4eba] ");
                    }
                    if (weaponStats.specialEffects().contains((Object)SpecialEffect.SIXTH_SENSE) && this.checkSixthSense(player)) {
                        stringBuilder.append("\u00a7e\u00a7l[\u6bba\u6c17\u611f\u77e5\u8b66\u544a] ");
                    }
                    if (stringBuilder.length() > 0) {
                        player.sendActionBar((Component)Component.text((String)stringBuilder.toString().trim()));
                    }
                    if (weaponStats.specialEffects().contains((Object)SpecialEffect.HAWKEYE)) {
                        for (Entity entity : player.getNearbyEntities(50.0, 50.0, 50.0)) {
                            Player player2;
                            if (!(entity instanceof Player) || (player2 = (Player)entity) == player) continue;
                            player2.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 40, 0, false, false, false));
                        }
                    }
                });
            }
            if ((itemStack4 = player.getInventory().getLeggings()) != null) {
                this.pdcManager.readStats(itemStack4).ifPresent(weaponStats -> {
                    long l;
                    Set<SpecialEffect> set = weaponStats.specialEffects();
                    if (set.contains((Object)SpecialEffect.JUMP_BOOST)) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 400, 1, false, false, true));
                    }
                    if (set.contains((Object)SpecialEffect.WEB_WALKER) && player.getLocation().getBlock().getType() == Material.COBWEB) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 2, false, false, true));
                    }
                    if (set.contains((Object)SpecialEffect.COMBAT_MANEUVER)) {
                        l = this.pdcManager.getLastCombatTime((Entity)player);
                        if (System.currentTimeMillis() - l < 5000L) {
                            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 0, false, false, true));
                        }
                    }
                    if (set.contains((Object)SpecialEffect.RETREAT)) {
                        double d = player.getAttribute(Attribute.MAX_HEALTH).getValue();
                        if (player.getHealth() / d <= 0.3) {
                            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 0, false, false, true));
                        }
                    }
                    if (set.contains((Object)SpecialEffect.WIND_RUNNER) && player.getTicksLived() % 200 == 0 && player.getVelocity().length() > 0.05) {
                        player.setVelocity(player.getLocation().getDirection().setY(0.1).normalize().multiply(1.2));
                        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 10, 0.2, 0.2, 0.2, 0.1);
                        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 1.5f);
                    }
                    if (set.contains((Object)SpecialEffect.SHADOW_STEP) && (l = player.getWorld().getTime()) >= 13000L && l <= 23000L) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 0, false, false, true));
                    }
                });
            }
            if ((itemStack3 = player.getInventory().getChestplate()) != null) {
                this.pdcManager.readStats(itemStack3).ifPresent(weaponStats -> {
                    if (weaponStats.specialEffects().contains((Object)SpecialEffect.DETOX)) {
                        PotionEffect potionEffect;
                        if (player.hasPotionEffect(PotionEffectType.POISON) && (potionEffect = player.getPotionEffect(PotionEffectType.POISON)) != null && potionEffect.getDuration() > 20) {
                            player.removePotionEffect(PotionEffectType.POISON);
                            player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, potionEffect.getDuration() - 20, potionEffect.getAmplifier(), potionEffect.isAmbient(), potionEffect.hasParticles(), potionEffect.hasIcon()));
                        }
                        if (player.hasPotionEffect(PotionEffectType.WITHER) && (potionEffect = player.getPotionEffect(PotionEffectType.WITHER)) != null && potionEffect.getDuration() > 20) {
                            player.removePotionEffect(PotionEffectType.WITHER);
                            player.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, potionEffect.getDuration() - 20, potionEffect.getAmplifier(), potionEffect.isAmbient(), potionEffect.hasParticles(), potionEffect.hasIcon()));
                        }
                    }
                    if (weaponStats.specialEffects().contains((Object)SpecialEffect.SAILOR) && player.isInsideVehicle() && player.getVehicle() instanceof Boat) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1, false, false, true));
                    }
                    if (weaponStats.specialEffects().contains((Object)SpecialEffect.BLESSING_ARMOR) && player.getTicksLived() % 300 == 0) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 40, 1, false, false, true));
                    }
                    if (weaponStats.specialEffects().contains((Object)SpecialEffect.OUT_OF_COMBAT_REGEN)) {
                        long l = this.pdcManager.getLastCombatTime((Entity)player);
                        if (System.currentTimeMillis() - l > 5000L) {
                            double d = player.getAttribute(Attribute.MAX_HEALTH).getValue();
                            double d2 = player.getHealth();
                            if (d2 < d) {
                                player.setHealth(Math.min(d, d2 + 0.5));
                            }
                        }
                    }
                });
            }
            if ((itemStack2 = player.getInventory().getBoots()) != null) {
                this.pdcManager.readStats(itemStack2).ifPresent(weaponStats -> {
                    long l;
                    long l2;
                    long l3;
                    Set<SpecialEffect> set = weaponStats.specialEffects();
                    if (set.contains((Object)SpecialEffect.FARMER_BOOTS)) {
                        Material material = player.getLocation().getBlock().getType();
                        Material material2 = player.getLocation().add(0.0, -1.0, 0.0).getBlock().getType();
                        if (material2 == Material.FARMLAND || material.name().contains("STEM") || material.name().contains("CROP") || material == Material.WHEAT || material == Material.CARROTS || material == Material.POTATOES || material == Material.BEETROOTS) {
                            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 0, false, false, true));
                        }
                    }
                    if (set.contains((Object)SpecialEffect.FISHERMAN_BOOTS) && player.getEyeLocation().getBlock().getType() != Material.WATER && player.getLocation().getBlock().getType() == Material.WATER) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 0, false, false, true));
                    }
                    if (set.contains((Object)SpecialEffect.SOLAR_PACE) && ((l3 = player.getWorld().getTime()) < 13000L || l3 > 23000L)) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 0, false, false, true));
                    }
                    if (set.contains((Object)SpecialEffect.SHUNPO) && player.isSneaking() && !player.isOnGround() && player.getVelocity().getY() > 0.1 && (l2 = System.currentTimeMillis()) - (l = this.pdcManager.getShunpoLastUse((Entity)player)) > 4000L) {
                        this.pdcManager.setShunpoLastUse((Entity)player, l2);
                        Vector vector = player.getLocation().getDirection().setY(0.2).normalize().multiply(1.5);
                        player.setVelocity(vector);
                        player.getWorld().spawnParticle(Particle.FLASH, player.getLocation(), 1, 0.0, 0.0, 0.0, 0.0);
                        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_SHOOT, 1.0f, 1.5f);
                    }
                    if (set.contains((Object)SpecialEffect.GLIDE) && !player.isOnGround() && player.getVelocity().getY() < -0.1 && player.isSneaking()) {
                        player.setVelocity(player.getVelocity().setY(-0.1));
                        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 2, 0.1, 0.1, 0.1, 0.01);
                    }
                    if (set.contains((Object)SpecialEffect.THUNDER_RUN)) {
                        if (player.isSprinting()) {
                            int n = this.pdcManager.getSprintDuration((Entity)player) + 20;
                            this.pdcManager.setSprintDuration((Entity)player, n);
                            if (n > 100) {
                                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 2, false, false, true));
                                player.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, player.getLocation(), 2, 0.2, 0.2, 0.2, 0.1);
                            } else if (n > 60) {
                                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1, false, false, true));
                            }
                        } else {
                            this.pdcManager.setSprintDuration((Entity)player, 0);
                        }
                    }
                });
            }
            if ((itemStack = player.getInventory().getItemInMainHand()) != null && itemStack.getType() == Material.TRIDENT) {
                this.pdcManager.readStats(itemStack).ifPresent(weaponStats -> {
                    if (weaponStats.specialEffects().contains((Object)SpecialEffect.TIDE) && player.getEyeLocation().getBlock().getType() == Material.WATER) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1, false, false, true));
                    }
                });
            }
            if ((attributeInstance = player.getAttribute(Attribute.ENTITY_INTERACTION_RANGE)) != null) {
                NamespacedKey namespacedKey = new NamespacedKey("domcore", "lance_reach");
                attributeInstance.removeModifier((Key)namespacedKey);
                if (itemStack != null) {
                    if (this.pdcManager.isLance(itemStack)) {
                        if (player.isInsideVehicle() && player.getVehicle() instanceof AbstractHorse) {
                            attributeInstance.addModifier(new AttributeModifier(namespacedKey, 1.0, AttributeModifier.Operation.ADD_NUMBER));
                        }
                    } else if (this.pdcManager.isSpear(itemStack)) {
                        attributeInstance.addModifier(new AttributeModifier(namespacedKey, 1.0, AttributeModifier.Operation.ADD_NUMBER));
                    }
                }
            }
        }
    }

    private void migrateEquipment(Player player) {
        // 部位別キーへ移行する前に鑑定した防具は、装備したままだと防御力が欠けたままになる。
        // 装備中の4部位だけ作り直す（未装備のものは修飾子が働かないので実害がない）。
        PlayerInventory playerInventory = player.getInventory();
        ItemStack itemStack = playerInventory.getHelmet();
        if (itemStack != null && this.randomWeaponManager.migrateLegacyModifiers(itemStack)) {
            playerInventory.setHelmet(itemStack);
        }
        ItemStack itemStack2 = playerInventory.getChestplate();
        if (itemStack2 != null && this.randomWeaponManager.migrateLegacyModifiers(itemStack2)) {
            playerInventory.setChestplate(itemStack2);
        }
        ItemStack itemStack3 = playerInventory.getLeggings();
        if (itemStack3 != null && this.randomWeaponManager.migrateLegacyModifiers(itemStack3)) {
            playerInventory.setLeggings(itemStack3);
        }
        ItemStack itemStack4 = playerInventory.getBoots();
        if (itemStack4 != null && this.randomWeaponManager.migrateLegacyModifiers(itemStack4)) {
            playerInventory.setBoots(itemStack4);
        }
    }

    @EventHandler
    public void onExpChange(PlayerExpChangeEvent playerExpChangeEvent) {
        int n = playerExpChangeEvent.getAmount();
        if (n <= 0) {
            return;
        }
        Player player = playerExpChangeEvent.getPlayer();
        double d = 1.0;
        for (ItemStack itemStack : player.getInventory().getArmorContents()) {
            if (!this.hasXpBoost(itemStack)) continue;
            d += 0.15;
        }
        // 経験値獲得量UPはツルハシ・クワにも付くので、メインハンドも見る。
        // オフハンドは「使っていない道具」でも倍率を積めてしまうので対象外。
        if (this.hasXpBoost(player.getInventory().getItemInMainHand())) {
            d += 0.15;
        }
        if (d > 1.0) {
            // (int) の切り捨てだと 1 オーブ 6 以下（採掘のほとんど）が一切増えないため、
            // 端数を確率で切り上げる。期待値はちょうど d 倍になる。
            double d2 = (double)n * d;
            int n2 = (int)d2;
            playerExpChangeEvent.setAmount(n2 + (ThreadLocalRandom.current().nextDouble() < d2 - (double)n2 ? 1 : 0));
        }
    }

    private boolean hasXpBoost(ItemStack itemStack) {
        return itemStack != null && this.pdcManager.readStats(itemStack).map(weaponStats -> weaponStats.specialEffects().contains((Object)SpecialEffect.XP_BOOST)).orElse(false).booleanValue();
    }

    private boolean checkThermalVision(Player player) {
        Block block = player.getLocation().getBlock();
        for (int i = -3; i <= 3; ++i) {
            for (int j = -3; j <= 3; ++j) {
                for (int k = -3; k <= 3; ++k) {
                    Material material = block.getRelative(i, j, k).getType();
                    if (material != Material.LAVA && material != Material.FIRE && material != Material.SOUL_FIRE) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private int getNearbyPlayersCount(Player player) {
        int n = 0;
        for (Entity entity : player.getNearbyEntities(20.0, 20.0, 20.0)) {
            if (!(entity instanceof Player) || entity == player) continue;
            ++n;
        }
        return n;
    }

    private boolean checkSixthSense(Player player) {
        for (Entity entity : player.getNearbyEntities(5.0, 5.0, 5.0)) {
            if (!(entity instanceof LivingEntity) || entity instanceof Player) continue;
            Vector vector = entity.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
            Vector vector2 = player.getLocation().getDirection().setY(0).normalize();
            double d = vector2.dot(vector);
            if (!(d < -0.5)) continue;
            return true;
        }
        return false;
    }
}

