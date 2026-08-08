/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Multimap
 *  net.kyori.adventure.text.Component
 *  net.kyori.adventure.text.TextComponent
 *  org.bukkit.Material
 *  org.bukkit.NamespacedKey
 *  org.bukkit.attribute.Attribute
 *  org.bukkit.attribute.AttributeModifier
 *  org.bukkit.attribute.AttributeModifier$Operation
 *  org.bukkit.inventory.EquipmentSlotGroup
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package net.domcore.randomweapon.manager;

import com.google.common.collect.Multimap;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.domcore.randomweapon.config.RandomWeaponConfig;
import net.domcore.randomweapon.manager.AppraisalManager;
import net.domcore.randomweapon.manager.EffectManager;
import net.domcore.randomweapon.manager.LoreManager;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.manager.QualityManager;
import net.domcore.randomweapon.manager.StatManager;
import net.domcore.randomweapon.model.SpecialEffect;
import net.domcore.randomweapon.model.WeaponQuality;
import net.domcore.randomweapon.model.WeaponStats;
import net.domcore.randomweapon.util.WeaponTypeUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class RandomWeaponManager {
    // 部位別に分ける前の防具用キー名（接尾辞なし）。この名前が残っていれば作り直しの対象。
    private static final String[] LEGACY_ARMOR_KEYS = new String[]{"bonus_defense", "armor_toughness", "armor_knockback"};
    private final RandomWeaponConfig config;
    private final AppraisalManager appraisalManager;
    private final LoreManager loreManager;
    private final PDCManager pdcManager;

    public RandomWeaponManager(RandomWeaponConfig randomWeaponConfig, QualityManager qualityManager, StatManager statManager, EffectManager effectManager, LoreManager loreManager, PDCManager pDCManager) {
        this.config = randomWeaponConfig;
        this.loreManager = loreManager;
        this.pdcManager = pDCManager;
        this.appraisalManager = new AppraisalManager(qualityManager, statManager, effectManager);
    }

    public ItemStack generateWithQuality(ItemStack itemStack, Optional<WeaponQuality> optional) {
        if (!WeaponTypeUtil.isAppraisable(itemStack.getType())) {
            return itemStack;
        }
        WeaponStats weaponStats = optional.isPresent() ? this.appraisalManager.rollAppraisalWithFixedQuality(itemStack.getType(), optional.get()) : this.appraisalManager.rollAppraisal(itemStack.getType());
        this.applyFinalStats(itemStack, weaponStats);
        return itemStack;
    }

    public void applyFinalStats(ItemStack itemStack, WeaponStats weaponStats) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            RandomWeaponManager.clearDomCoreModifiers(itemMeta);
            Material material = itemStack.getType();
            if (WeaponTypeUtil.isWeapon(material)) {
                // 逆コンパイラが宣言を落としていたので double として補った（どちらも戻り値が double）。
                double var5_5 = this.getBaseAttackValue(material);
                double var7_7 = var5_5 - 1.0 + (double)weaponStats.bonusAttackDamage();
                itemMeta.addAttributeModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(new NamespacedKey("domcore", "attack_damage"), var7_7, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
                double d = this.getBaseAttackSpeed(material);
                double d2 = d + weaponStats.bonusAttackSpeed();
                itemMeta.addAttributeModifier(Attribute.ATTACK_SPEED, new AttributeModifier(new NamespacedKey("domcore", "attack_speed"), d2, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
            } else if (WeaponTypeUtil.isArmor(material)) {
                double d;
                // 同上。防具側の分岐でも宣言が落ちていた。
                double var5_5 = this.getBaseArmorValue(material);
                double var7_7 = var5_5 + (double)weaponStats.bonusAttackDamage();
                EquipmentSlotGroup equipmentSlotGroup = this.getEquipmentSlot(material);
                // 防具は4部位が同時に装備されるので、キーを部位ごとに分ける。
                // 同じキーだと AttributeInstance が1つしか保持できず、残りの部位が黙って消える。
                itemMeta.addAttributeModifier(Attribute.ARMOR, new AttributeModifier(this.slotKey("bonus_defense", equipmentSlotGroup), var7_7, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                double d3 = this.getBaseArmorToughness(material);
                if (d3 > 0.0) {
                    itemMeta.addAttributeModifier(Attribute.ARMOR_TOUGHNESS, new AttributeModifier(this.slotKey("armor_toughness", equipmentSlotGroup), d3, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                }
                if ((d = this.getBaseKnockbackResistance(material)) > 0.0) {
                    itemMeta.addAttributeModifier(Attribute.KNOCKBACK_RESISTANCE, new AttributeModifier(this.slotKey("armor_knockback", equipmentSlotGroup), d, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                }
            } else if (WeaponTypeUtil.isTool(material)) {
                itemMeta.addAttributeModifier(Attribute.MINING_EFFICIENCY, new AttributeModifier(new NamespacedKey("domcore", "bonus_mining"), (double)weaponStats.bonusAttackDamage(), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
                itemMeta.addAttributeModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(new NamespacedKey("domcore", "attack_damage"), this.getBaseAttackValue(material) - 1.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
                itemMeta.addAttributeModifier(Attribute.ATTACK_SPEED, new AttributeModifier(new NamespacedKey("domcore", "attack_speed"), this.getBaseAttackSpeed(material), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
            }
            this.applyPassiveEffects(itemMeta, material, weaponStats.specialEffects());
            itemStack.setItemMeta(itemMeta);
            int n = this.pdcManager.getPlayerKills(itemStack);
            int n2 = this.pdcManager.getMobKills(itemStack);
            int n3 = this.pdcManager.getBrokenBlocks(itemStack);
            int n4 = this.pdcManager.getTilledBlocks(itemStack);
            int n5 = this.pdcManager.getRangedHits(itemStack);
            this.loreManager.applyLore(itemStack, weaponStats, n, n2, n3, n4, n5);
            this.pdcManager.writeStats(itemStack, weaponStats);
        }
    }

    public boolean migrateLegacyModifiers(ItemStack itemStack) {
        // 旧キー（接尾辞なし）のまま出回っている鑑定済み防具を、PDC の値から作り直す。
        // applyFinalStats が先に clearDomCoreModifiers で全て剥がしてから
        // WeaponStats を正として付け直すので、何度呼んでも結果は同じ。
        if (itemStack == null || !WeaponTypeUtil.isArmor(itemStack.getType())) {
            return false;
        }
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null || !RandomWeaponManager.hasLegacyArmorModifier(itemMeta)) {
            return false;
        }
        Optional<WeaponStats> optional = this.pdcManager.readStats(itemStack);
        if (optional.isEmpty()) {
            // ユニーク武器など PDC に正が無いものは触らない
            return false;
        }
        this.applyFinalStats(itemStack, optional.get());
        return true;
    }

    private static boolean hasLegacyArmorModifier(ItemMeta itemMeta) {
        Multimap<Attribute, AttributeModifier> multimap = itemMeta.getAttributeModifiers();
        if (multimap == null) {
            return false;
        }
        for (AttributeModifier attributeModifier : multimap.values()) {
            NamespacedKey namespacedKey = attributeModifier.getKey();
            if (namespacedKey == null || !"domcore".equals(namespacedKey.getNamespace())) continue;
            for (String string : LEGACY_ARMOR_KEYS) {
                if (!string.equals(namespacedKey.getKey())) continue;
                return true;
            }
        }
        return false;
    }

    public ItemStack createYoguire() {
        ItemStack itemStack = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setCustomModelData(Integer.valueOf(10001));
            itemMeta.displayName((Component)Component.text((String)"\u00a75\u00a7l\u591c\u55b0"));
            ArrayList<TextComponent> arrayList = new ArrayList<TextComponent>();
            arrayList.add(Component.text((String)"\u00a7d\u00a7l\u3010\u30d1\u30c3\u30b7\u30d6\u52b9\u679c\u3011"));
            arrayList.add(Component.text((String)"  \u00a77\u591c\u306e\u9593\u653b\u6483\u529b\u30a2\u30c3\u30d7"));
            itemMeta.lore(arrayList);
            itemStack.setItemMeta(itemMeta);
        }
        this.pdcManager.setYoguire(itemStack, true);
        this.pdcManager.setYobami(itemStack, true);
        this.pdcManager.setIdentified(itemStack, true);
        return itemStack;
    }

    public ItemStack createHeavyGreataxe() {
        ItemStack itemStack = new ItemStack(Material.DIAMOND_AXE);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setCustomModelData(Integer.valueOf(10002));
            itemMeta.displayName((Component)Component.text((String)"\u00a7f\u91cd\u7834\u306e\u65a7"));
            ArrayList<TextComponent> arrayList = new ArrayList<TextComponent>();
            arrayList.add(Component.text((String)"\u00a7d\u00a7l\u3010\u30d1\u30c3\u30b7\u30d6\u52b9\u679c\u3011"));
            arrayList.add(Component.text((String)"  \u00a77\u653b\u6483\u529b: 10.0"));
            arrayList.add(Component.text((String)"  \u00a77\u653b\u6483\u901f\u5ea6: 0.8 (\u3084\u3084\u9045\u3044)"));
            itemMeta.lore(arrayList);
            RandomWeaponManager.clearDomCoreModifiers(itemMeta);
            itemMeta.addAttributeModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(new NamespacedKey("domcore", "attack_damage"), 9.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
            itemMeta.addAttributeModifier(Attribute.ATTACK_SPEED, new AttributeModifier(new NamespacedKey("domcore", "attack_speed"), -3.2, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
            itemStack.setItemMeta(itemMeta);
        }
        this.pdcManager.setHeavyGreataxe(itemStack, true);
        this.pdcManager.setIdentified(itemStack, true);
        return itemStack;
    }

    public ItemStack createRapier() {
        ItemStack itemStack = new ItemStack(Material.IRON_SWORD);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setCustomModelData(Integer.valueOf(10003));
            itemMeta.displayName((Component)Component.text((String)"\u00a7f\u30ec\u30a4\u30d4\u30a2"));
            ArrayList<TextComponent> arrayList = new ArrayList<TextComponent>();
            arrayList.add(Component.text((String)"\u00a77\u653b\u6483\u529b: 3.0"));
            arrayList.add(Component.text((String)"  \u00a77\u653b\u6483\u901f\u5ea6: 3.0 (\u975e\u5e38\u306b\u901f\u3044)"));
            itemMeta.lore(arrayList);
            RandomWeaponManager.clearDomCoreModifiers(itemMeta);
            itemMeta.addAttributeModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(new NamespacedKey("domcore", "attack_damage"), 2.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
            itemMeta.addAttributeModifier(Attribute.ATTACK_SPEED, new AttributeModifier(new NamespacedKey("domcore", "attack_speed"), -1.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
            itemStack.setItemMeta(itemMeta);
        }
        this.pdcManager.setRapier(itemStack, true);
        this.pdcManager.setIdentified(itemStack, true);
        return itemStack;
    }

    public ItemStack createLance() {
        ItemStack itemStack = new ItemStack(Material.IRON_SWORD);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setCustomModelData(Integer.valueOf(10004));
            itemMeta.displayName((Component)Component.text((String)"\u00a7f\u30e9\u30f3\u30b9"));
            ArrayList<TextComponent> arrayList = new ArrayList<TextComponent>();
            arrayList.add(Component.text((String)"\u00a7d\u00a7l\u3010\u30d1\u30c3\u30b7\u30d6\u52b9\u679c\u3011"));
            arrayList.add(Component.text((String)"  \u00a77\u653b\u6483\u529b: 6.0 (\u9a0e\u4e57\u6642: 8.0)"));
            arrayList.add(Component.text((String)"  \u00a77\u9a0e\u4e57\u6642\u5c04\u7a0b: +1.0"));
            itemMeta.lore(arrayList);
            RandomWeaponManager.clearDomCoreModifiers(itemMeta);
            itemMeta.addAttributeModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(new NamespacedKey("domcore", "attack_damage"), 5.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
            itemMeta.addAttributeModifier(Attribute.ATTACK_SPEED, new AttributeModifier(new NamespacedKey("domcore", "attack_speed"), -2.4, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
            itemStack.setItemMeta(itemMeta);
        }
        this.pdcManager.setLance(itemStack, true);
        this.pdcManager.setIdentified(itemStack, true);
        return itemStack;
    }

    public ItemStack createCypressStick() {
        ItemStack itemStack = new ItemStack(Material.WOODEN_SWORD);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setCustomModelData(Integer.valueOf(10005));
            itemMeta.displayName((Component)Component.text((String)"\u00a7f\u30d2\u30ce\u30ad\u306e\u68d2"));
            itemStack.setItemMeta(itemMeta);
        }
        this.pdcManager.setCypressStick(itemStack, true);
        this.pdcManager.setIdentified(itemStack, true);
        return itemStack;
    }

    public ItemStack createWoodenBat() {
        ItemStack itemStack = new ItemStack(Material.WOODEN_SWORD);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setCustomModelData(Integer.valueOf(10006));
            itemMeta.displayName((Component)Component.text((String)"\u00a7f\u6728\u88fd\u30d0\u30c3\u30c8"));
            itemStack.setItemMeta(itemMeta);
        }
        this.pdcManager.setWoodenBat(itemStack, true);
        this.pdcManager.setIdentified(itemStack, true);
        return itemStack;
    }

    public ItemStack createMetalBat() {
        ItemStack itemStack = new ItemStack(Material.IRON_SWORD);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setCustomModelData(Integer.valueOf(10007));
            itemMeta.displayName((Component)Component.text((String)"\u00a7f\u91d1\u5c5e\u30d0\u30c3\u30c8"));
            ArrayList<TextComponent> arrayList = new ArrayList<TextComponent>();
            arrayList.add(Component.text((String)"\u00a7d\u00a7l\u3010\u30d1\u30c3\u30b7\u30d6\u52b9\u679c\u3011"));
            arrayList.add(Component.text((String)"  \u00a77\u6bb4\u3063\u305f\u76f8\u624b\u3092\u5439\u304d\u98db\u3070\u3059"));
            itemMeta.lore(arrayList);
            itemStack.setItemMeta(itemMeta);
        }
        this.pdcManager.setMetalBat(itemStack, true);
        this.pdcManager.setIdentified(itemStack, true);
        return itemStack;
    }

    public ItemStack createSpear() {
        ItemStack itemStack = new ItemStack(Material.TRIDENT);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setCustomModelData(Integer.valueOf(10008));
            itemMeta.displayName((Component)Component.text((String)"\u00a7f\u30b9\u30d4\u30a2"));
            ArrayList<TextComponent> arrayList = new ArrayList<TextComponent>();
            arrayList.add(Component.text((String)"\u00a7d\u00a7l\u3010\u30d1\u30c3\u30b7\u30d6\u52b9\u679c\u3011"));
            arrayList.add(Component.text((String)"  \u00a77\u6575\u3068\u8ddd\u96e2\u304c\u3042\u308b\u307b\u3069\u653b\u6483\u529b\u4e0a\u6607 (3.0\uff5e9.0)"));
            arrayList.add(Component.text((String)"  \u00a77\u5c04\u7a0b: +1.0"));
            itemMeta.lore(arrayList);
            RandomWeaponManager.clearDomCoreModifiers(itemMeta);
            itemMeta.addAttributeModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(new NamespacedKey("domcore", "attack_damage"), 2.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
            itemMeta.addAttributeModifier(Attribute.ATTACK_SPEED, new AttributeModifier(new NamespacedKey("domcore", "attack_speed"), -2.9, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
            itemStack.setItemMeta(itemMeta);
        }
        this.pdcManager.setSpear(itemStack, true);
        this.pdcManager.setIdentified(itemStack, true);
        return itemStack;
    }

    private void applyPassiveEffects(ItemMeta itemMeta, Material material, Set<SpecialEffect> set) {
        EquipmentSlotGroup equipmentSlotGroup = this.getEquipmentSlot(material);
        for (SpecialEffect specialEffect : set) {
            switch (specialEffect) {
                case MAX_HEALTH: {
                    itemMeta.addAttributeModifier(Attribute.MAX_HEALTH, new AttributeModifier(new NamespacedKey("domcore", "effect_health"), 4.0, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                    break;
                }
                case KNOCKBACK_RESIST: {
                    itemMeta.addAttributeModifier(Attribute.KNOCKBACK_RESISTANCE, new AttributeModifier(new NamespacedKey("domcore", "effect_kb"), 0.2, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                    break;
                }
                case MOVE_SPEED: {
                    itemMeta.addAttributeModifier(Attribute.MOVEMENT_SPEED, new AttributeModifier(new NamespacedKey("domcore", "effect_speed"), 0.02, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                    break;
                }
                case SPRINT_SPEED: {
                    itemMeta.addAttributeModifier(Attribute.MOVEMENT_SPEED, new AttributeModifier(new NamespacedKey("domcore", "effect_sprint"), 0.05, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                    break;
                }
                case HEAVY_ARMOR: {
                    itemMeta.addAttributeModifier(Attribute.ARMOR, new AttributeModifier(new NamespacedKey("domcore", "effect_heavy_def"), 10.0, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                    itemMeta.addAttributeModifier(Attribute.MOVEMENT_SPEED, new AttributeModifier(new NamespacedKey("domcore", "effect_heavy_speed"), -0.015, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                    break;
                }
                case CURSE: {
                    itemMeta.addAttributeModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(new NamespacedKey("domcore", "effect_curse_atk"), 3.0, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                    itemMeta.addAttributeModifier(Attribute.ARMOR, new AttributeModifier(new NamespacedKey("domcore", "effect_curse_def"), -4.0, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                    break;
                }
                case GOD_SPEED: {
                    itemMeta.addAttributeModifier(Attribute.MOVEMENT_SPEED, new AttributeModifier(new NamespacedKey("domcore", "effect_godspeed_spd"), 0.03, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                    itemMeta.addAttributeModifier(Attribute.ARMOR, new AttributeModifier(new NamespacedKey("domcore", "effect_godspeed_def"), -3.0, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                    break;
                }
                case STANCE: {
                    itemMeta.addAttributeModifier(Attribute.KNOCKBACK_RESISTANCE, new AttributeModifier(new NamespacedKey("domcore", "effect_stance"), 0.5, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                    break;
                }
                case TRAVERSAL: {
                    itemMeta.addAttributeModifier(Attribute.STEP_HEIGHT, new AttributeModifier(new NamespacedKey("domcore", "effect_traversal"), 0.6, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                    break;
                }
                case FEATHER_BOOTS: {
                    itemMeta.addAttributeModifier(Attribute.JUMP_STRENGTH, new AttributeModifier(new NamespacedKey("domcore", "effect_jump_str"), 0.2, AttributeModifier.Operation.ADD_NUMBER, equipmentSlotGroup));
                }
            }
        }
    }

    private double getBaseArmorValue(Material material) {
        String string = material.name();
        if (string.startsWith("LEATHER_")) {
            return switch (material) {
                case Material.LEATHER_BOOTS, Material.LEATHER_HELMET -> 1.0;
                case Material.LEATHER_LEGGINGS -> 2.0;
                case Material.LEATHER_CHESTPLATE -> 3.0;
                default -> 0.0;
            };
        }
        if (string.startsWith("CHAINMAIL_")) {
            return switch (material) {
                case Material.CHAINMAIL_BOOTS -> 1.0;
                case Material.CHAINMAIL_HELMET -> 2.0;
                case Material.CHAINMAIL_LEGGINGS -> 4.0;
                case Material.CHAINMAIL_CHESTPLATE -> 5.0;
                default -> 0.0;
            };
        }
        if (string.startsWith("IRON_")) {
            return switch (material) {
                case Material.IRON_BOOTS, Material.IRON_HELMET -> 2.0;
                case Material.IRON_LEGGINGS -> 5.0;
                case Material.IRON_CHESTPLATE -> 6.0;
                default -> 0.0;
            };
        }
        if (string.startsWith("GOLDEN_")) {
            return switch (material) {
                case Material.GOLDEN_BOOTS -> 1.0;
                case Material.GOLDEN_HELMET -> 2.0;
                case Material.GOLDEN_LEGGINGS -> 3.0;
                case Material.GOLDEN_CHESTPLATE -> 5.0;
                default -> 0.0;
            };
        }
        if (string.startsWith("DIAMOND_")) {
            return switch (material) {
                case Material.DIAMOND_BOOTS, Material.DIAMOND_HELMET -> 3.0;
                case Material.DIAMOND_LEGGINGS -> 6.0;
                case Material.DIAMOND_CHESTPLATE -> 8.0;
                default -> 0.0;
            };
        }
        if (string.startsWith("NETHERITE_")) {
            return switch (material) {
                case Material.NETHERITE_BOOTS, Material.NETHERITE_HELMET -> 3.0;
                case Material.NETHERITE_LEGGINGS -> 6.0;
                case Material.NETHERITE_CHESTPLATE -> 8.0;
                default -> 0.0;
            };
        }
        if (material == Material.TURTLE_HELMET) {
            return 2.0;
        }
        // WeaponTypeUtil.isArmor() は名前の接尾辞で拾うので、ここに来る素材は
        // バニラ防御力を足し直せずに 0 になる。黙って落とさず気付けるようにする。
        Bukkit.getLogger().warning("[DomCore] \u57fa\u790e\u9632\u5fa1\u529b\u3092\u628a\u63e1\u3057\u3066\u3044\u306a\u3044\u9632\u5177\u3067\u3059: " + material.name() + " \u2014 0 \u3068\u3057\u3066\u6271\u3044\u307e\u3059\u3002getBaseArmorValue \u3078\u8ffd\u8a18\u3057\u3066\u304f\u3060\u3055\u3044\u3002");
        return 0.0;
    }

    private double getBaseArmorToughness(Material material) {
        if (material.name().startsWith("DIAMOND_")) {
            return 2.0;
        }
        return material.name().startsWith("NETHERITE_") ? 3.0 : 0.0;
    }

    private NamespacedKey slotKey(String string, EquipmentSlotGroup equipmentSlotGroup) {
        // 部位ごとに別のキーにする。MAINHAND だけは既存の武器・道具のキーと合わせるため接尾辞なし。
        String string2 = "";
        if (equipmentSlotGroup == EquipmentSlotGroup.HEAD) {
            string2 = "_head";
        } else if (equipmentSlotGroup == EquipmentSlotGroup.CHEST) {
            string2 = "_chest";
        } else if (equipmentSlotGroup == EquipmentSlotGroup.LEGS) {
            string2 = "_legs";
        } else if (equipmentSlotGroup == EquipmentSlotGroup.FEET) {
            string2 = "_feet";
        }
        return new NamespacedKey("domcore", string + string2);
    }

    private EquipmentSlotGroup getEquipmentSlot(Material material) {
        String string = material.name();
        if (string.contains("HELMET")) {
            return EquipmentSlotGroup.HEAD;
        }
        if (string.contains("CHESTPLATE")) {
            return EquipmentSlotGroup.CHEST;
        }
        if (string.contains("LEGGINGS")) {
            return EquipmentSlotGroup.LEGS;
        }
        return string.contains("BOOTS") ? EquipmentSlotGroup.FEET : EquipmentSlotGroup.MAINHAND;
    }

    private double getBaseAttackValue(Material material) {
        return switch (material) {
            case Material.NETHERITE_SWORD -> 8.0;
            case Material.DIAMOND_SWORD -> 7.0;
            case Material.IRON_SWORD -> 6.0;
            case Material.STONE_SWORD -> 5.0;
            case Material.WOODEN_SWORD, Material.GOLDEN_SWORD -> 4.0;
            case Material.NETHERITE_AXE -> 10.0;
            case Material.DIAMOND_AXE, Material.IRON_AXE, Material.STONE_AXE -> 9.0;
            case Material.WOODEN_AXE, Material.GOLDEN_AXE -> 7.0;
            case Material.TRIDENT -> 9.0;
            case Material.NETHERITE_PICKAXE -> 6.0;
            case Material.DIAMOND_PICKAXE -> 5.0;
            case Material.IRON_PICKAXE -> 4.0;
            case Material.STONE_PICKAXE -> 3.0;
            case Material.WOODEN_PICKAXE, Material.GOLDEN_PICKAXE -> 2.0;
            case Material.NETHERITE_SHOVEL -> 6.5;
            case Material.DIAMOND_SHOVEL -> 5.5;
            case Material.IRON_SHOVEL -> 4.5;
            case Material.STONE_SHOVEL -> 3.5;
            case Material.WOODEN_SHOVEL, Material.GOLDEN_SHOVEL -> 2.5;
            default -> 1.0;
        };
    }

    private double getBaseAttackSpeed(Material material) {
        String string = material.name();
        if (material == Material.TRIDENT) {
            return -2.9;
        }
        if (string.endsWith("_SWORD")) {
            return -2.4;
        }
        if (string.endsWith("_AXE")) {
            return switch (material) {
                case Material.STONE_AXE, Material.WOODEN_AXE -> -3.2;
                case Material.NETHERITE_AXE, Material.DIAMOND_AXE -> -3.0;
                default -> -3.1;
            };
        }
        if (string.endsWith("_PICKAXE")) {
            return -2.8;
        }
        if (string.endsWith("_SHOVEL")) {
            return -3.0;
        }
        if (string.endsWith("_HOE")) {
            return switch (material) {
                case Material.DIAMOND_HOE, Material.NETHERITE_HOE -> 0.0;
                case Material.IRON_HOE -> -1.0;
                case Material.STONE_HOE -> -2.0;
                default -> -3.0;
            };
        }
        return -2.4;
    }

    private double getBaseKnockbackResistance(Material material) {
        return material.name().startsWith("NETHERITE_") && WeaponTypeUtil.isArmor(material) ? 0.1 : 0.0;
    }

    private static void clearDomCoreModifiers(ItemMeta itemMeta) {
        // 逆コンパイラが型引数を落として raw 型にしていたので、API どおりに戻した。
        // ItemMeta#getAttributeModifiers() は Multimap<Attribute, AttributeModifier> を返す。
        // entries() のコピーを回すのは、ループ中に removeAttributeModifier するため（元の実装のまま）。
        Multimap<Attribute, AttributeModifier> multimap = itemMeta.getAttributeModifiers();
        if (multimap != null) {
            for (Map.Entry<Attribute, AttributeModifier> entry : new ArrayList<>(multimap.entries())) {
                NamespacedKey namespacedKey = entry.getValue().getKey();
                if (namespacedKey == null || !"domcore".equals(namespacedKey.getNamespace())) continue;
                itemMeta.removeAttributeModifier(entry.getKey(), entry.getValue());
            }
        }
    }
}

