/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Location
 *  org.bukkit.entity.Display$Billboard
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.TextDisplay
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.persistence.PersistentDataType
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitRunnable
 */
package net.domcore.randomweapon.manager;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.domcore.DomCorePlugin;
import net.domcore.randomweapon.model.SpecialEffect;
import net.domcore.randomweapon.model.WeaponQuality;
import net.domcore.randomweapon.model.WeaponStats;
import net.domcore.randomweapon.util.NamespacedKeys;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public final class PDCManager {
    private final NamespacedKeys keys;
    private final DomCorePlugin plugin;

    public PDCManager(NamespacedKeys namespacedKeys, DomCorePlugin domCorePlugin) {
        this.keys = namespacedKeys;
        this.plugin = domCorePlugin;
    }

    public void writeStats(ItemStack itemStack, WeaponStats weaponStats) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getStatsKey(), PersistentDataType.STRING, weaponStats.serialize());
            itemMeta.getPersistentDataContainer().set(this.keys.getIdentifiedKey(), PersistentDataType.BYTE, (byte)1);
            itemStack.setItemMeta(itemMeta);
        }
    }

    public Optional<WeaponStats> readStats(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            ItemMeta itemMeta = itemStack.getItemMeta();
            String string = (String)itemMeta.getPersistentDataContainer().get(this.keys.getStatsKey(), PersistentDataType.STRING);
            if (string != null && !string.isEmpty()) {
                try {
                    String[] stringArray = string.split(",");
                    if (stringArray.length < 5) {
                        return Optional.empty();
                    }
                    UUID uUID = UUID.fromString(stringArray[0]);
                    WeaponQuality weaponQuality = WeaponQuality.valueOf(stringArray[1]);
                    int n = Integer.parseInt(stringArray[2]);
                    int n2 = Integer.parseInt(stringArray[3]);
                    double d = 0.0;
                    // 旧フォーマット(5要素)は補正値なしで [4] が特殊効果、
                    // 新フォーマット(6要素)は [4] が補正値・[5] が特殊効果
                    String string2 = stringArray[4];
                    if (stringArray.length >= 6) {
                        d = Double.parseDouble(stringArray[4]);
                        string2 = stringArray[5];
                    }
                    if (!Double.isFinite(d)) {
                        d = 0.0;
                    }
                    d = Math.max(-10.0, Math.min(10.0, d));
                    n = Math.max(0, Math.min(100, n));
                    n2 = Math.max(0, Math.min(10000, n2));
                    Set<SpecialEffect> hashSet = new HashSet<SpecialEffect>();
                    if (!string2.equals("NONE")) {
                        for (String string3 : string2.split(";")) {
                            try {
                                hashSet.add(SpecialEffect.valueOf(string3));
                            }
                            catch (Exception exception) {
                                // empty catch block
                            }
                        }
                    }
                    return Optional.of(new WeaponStats(uUID, weaponQuality, n, n2, d, hashSet));
                }
                catch (Exception exception) {
                    return Optional.empty();
                }
            }
            return Optional.empty();
        }
        return Optional.empty();
    }

    public boolean isIdentified(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Byte by = (Byte)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getIdentifiedKey(), PersistentDataType.BYTE);
            return by != null && by == 1;
        }
        return false;
    }

    public void setIdentified(ItemStack itemStack, boolean bl) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getIdentifiedKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
            itemStack.setItemMeta(itemMeta);
        }
    }

    public void setCriticalUp(Entity entity, boolean bl) {
        entity.getPersistentDataContainer().set(this.keys.getCriticalUpKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
    }

    public boolean hasCriticalUp(Entity entity) {
        Byte by = (Byte)entity.getPersistentDataContainer().get(this.keys.getCriticalUpKey(), PersistentDataType.BYTE);
        return by != null && by == 1;
    }

    public void setSandbagItem(ItemStack itemStack, boolean bl) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getSandbagItemKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
            itemStack.setItemMeta(itemMeta);
        }
    }

    public boolean isSandbagItem(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Byte by = (Byte)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getSandbagItemKey(), PersistentDataType.BYTE);
            return by != null && by == 1;
        }
        return false;
    }

    public void setSandbagEntity(Entity entity, boolean bl) {
        entity.getPersistentDataContainer().set(this.keys.getSandbagEntityKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
    }

    public boolean isSandbagEntity(Entity entity) {
        Byte by = (Byte)entity.getPersistentDataContainer().get(this.keys.getSandbagEntityKey(), PersistentDataType.BYTE);
        return by != null && by == 1;
    }

    public void setSandbagTotalDamage(Entity entity, double d) {
        entity.getPersistentDataContainer().set(this.keys.getSandbagTotalDamageKey(), PersistentDataType.DOUBLE, d);
    }

    public double getSandbagTotalDamage(Entity entity) {
        Double d = (Double)entity.getPersistentDataContainer().get(this.keys.getSandbagTotalDamageKey(), PersistentDataType.DOUBLE);
        return d != null ? d : 0.0;
    }

    public void addSandbagDamage(Entity entity, double d) {
        double d2 = this.getSandbagTotalDamage(entity) + d;
        this.setSandbagTotalDamage(entity, d2);
        entity.customName((Component)Component.text((String)String.format("\u00a7a\u30b5\u30f3\u30c9\u30d0\u30c3\u30b0 \u00a77[\u30c0\u30e1\u30fc\u30b8: %.1f]", d2)));
    }

    public void displayDamage(Entity entity, double d) {
        Location location = entity.getLocation().add(0.0, entity.getHeight() + 0.5, 0.0);
        final TextDisplay textDisplay = (TextDisplay)entity.getWorld().spawn(location, TextDisplay.class);
        textDisplay.setText(String.format("\u00a7c-%.1f", d));
        textDisplay.setBillboard(Display.Billboard.CENTER);
        textDisplay.setPersistent(false);
        new BukkitRunnable(){

            public void run() {
                textDisplay.remove();
            }
        }.runTaskLater((Plugin)this.plugin, 40L);
    }

    public int getPlayerKills(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Integer n = (Integer)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getPlayerKillsKey(), PersistentDataType.INTEGER);
            return n != null ? n : 0;
        }
        return 0;
    }

    public void setPlayerKills(ItemStack itemStack, int n) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getPlayerKillsKey(), PersistentDataType.INTEGER, n);
            itemStack.setItemMeta(itemMeta);
        }
    }

    public int getMobKills(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Integer n = (Integer)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getMobKillsKey(), PersistentDataType.INTEGER);
            return n != null ? n : 0;
        }
        return 0;
    }

    public void setMobKills(ItemStack itemStack, int n) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getMobKillsKey(), PersistentDataType.INTEGER, n);
            itemStack.setItemMeta(itemMeta);
        }
    }

    public int getBrokenBlocks(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Integer n = (Integer)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getBrokenBlocksKey(), PersistentDataType.INTEGER);
            return n != null ? n : 0;
        }
        return 0;
    }

    public void setBrokenBlocks(ItemStack itemStack, int n) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getBrokenBlocksKey(), PersistentDataType.INTEGER, n);
            itemStack.setItemMeta(itemMeta);
        }
    }

    public int getTilledBlocks(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Integer n = (Integer)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getTilledBlocksKey(), PersistentDataType.INTEGER);
            return n != null ? n : 0;
        }
        return 0;
    }

    public void setTilledBlocks(ItemStack itemStack, int n) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getTilledBlocksKey(), PersistentDataType.INTEGER, n);
            itemStack.setItemMeta(itemMeta);
        }
    }

    public int getRangedHits(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Integer n = (Integer)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getRangedHitsKey(), PersistentDataType.INTEGER);
            return n != null ? n : 0;
        }
        return 0;
    }

    public void setRangedHits(ItemStack itemStack, int n) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getRangedHitsKey(), PersistentDataType.INTEGER, n);
            itemStack.setItemMeta(itemMeta);
        }
    }

    public void setYoguire(ItemStack itemStack, boolean bl) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getYoguireKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
            itemStack.setItemMeta(itemMeta);
        }
    }

    public boolean isYoguire(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Byte by = (Byte)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getYoguireKey(), PersistentDataType.BYTE);
            return by != null && by == 1;
        }
        return false;
    }

    public void setYobami(ItemStack itemStack, boolean bl) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getYobamiKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
            itemStack.setItemMeta(itemMeta);
        }
    }

    public boolean isYobami(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Byte by = (Byte)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getYobamiKey(), PersistentDataType.BYTE);
            return by != null && by == 1;
        }
        return false;
    }

    public void setAppraiserNpc(Entity entity, boolean bl) {
        entity.getPersistentDataContainer().set(this.keys.getAppraiserNpcKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
    }

    public boolean isAppraiserNpc(Entity entity) {
        Byte by = (Byte)entity.getPersistentDataContainer().get(this.keys.getAppraiserNpcKey(), PersistentDataType.BYTE);
        return by != null && by == 1;
    }

    public void setHeavyGreataxe(ItemStack itemStack, boolean bl) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getHeavyGreataxeKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
            itemStack.setItemMeta(itemMeta);
        }
    }

    public boolean isHeavyGreataxe(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Byte by = (Byte)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getHeavyGreataxeKey(), PersistentDataType.BYTE);
            return by != null && by == 1;
        }
        return false;
    }

    public void setRapier(ItemStack itemStack, boolean bl) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getRapierKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
            itemStack.setItemMeta(itemMeta);
        }
    }

    public boolean isRapier(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Byte by = (Byte)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getRapierKey(), PersistentDataType.BYTE);
            return by != null && by == 1;
        }
        return false;
    }

    public void setLance(ItemStack itemStack, boolean bl) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getLanceKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
            itemStack.setItemMeta(itemMeta);
        }
    }

    public boolean isLance(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Byte by = (Byte)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getLanceKey(), PersistentDataType.BYTE);
            return by != null && by == 1;
        }
        return false;
    }

    public void setCypressStick(ItemStack itemStack, boolean bl) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getCypressStickKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
            itemStack.setItemMeta(itemMeta);
        }
    }

    public boolean isCypressStick(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Byte by = (Byte)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getCypressStickKey(), PersistentDataType.BYTE);
            return by != null && by == 1;
        }
        return false;
    }

    public void setWoodenBat(ItemStack itemStack, boolean bl) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getWoodenBatKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
            itemStack.setItemMeta(itemMeta);
        }
    }

    public boolean isWoodenBat(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Byte by = (Byte)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getWoodenBatKey(), PersistentDataType.BYTE);
            return by != null && by == 1;
        }
        return false;
    }

    public void setMetalBat(ItemStack itemStack, boolean bl) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getMetalBatKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
            itemStack.setItemMeta(itemMeta);
        }
    }

    public boolean isMetalBat(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Byte by = (Byte)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getMetalBatKey(), PersistentDataType.BYTE);
            return by != null && by == 1;
        }
        return false;
    }

    public void setUsedGuardianAngel(Entity entity, boolean bl) {
        entity.getPersistentDataContainer().set(this.keys.getGuardianAngelUsedKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
    }

    public boolean hasUsedGuardianAngel(Entity entity) {
        Byte by = (Byte)entity.getPersistentDataContainer().get(this.keys.getGuardianAngelUsedKey(), PersistentDataType.BYTE);
        return by != null && by == 1;
    }

    public void setLastCombatTime(Entity entity, long l) {
        entity.getPersistentDataContainer().set(this.keys.getLastCombatTimeKey(), PersistentDataType.LONG, l);
    }

    public long getLastCombatTime(Entity entity) {
        Long l = (Long)entity.getPersistentDataContainer().get(this.keys.getLastCombatTimeKey(), PersistentDataType.LONG);
        return l != null ? l : 0L;
    }

    public long getShunpoLastUse(Entity entity) {
        Long l = (Long)entity.getPersistentDataContainer().get(this.keys.getShunpoCooldownKey(), PersistentDataType.LONG);
        return l != null ? l : 0L;
    }

    public void setShunpoLastUse(Entity entity, long l) {
        entity.getPersistentDataContainer().set(this.keys.getShunpoCooldownKey(), PersistentDataType.LONG, l);
    }

    public int getSprintDuration(Entity entity) {
        Integer n = (Integer)entity.getPersistentDataContainer().get(this.keys.getSprintDurationKey(), PersistentDataType.INTEGER);
        return n != null ? n : 0;
    }

    public void setSprintDuration(Entity entity, int n) {
        entity.getPersistentDataContainer().set(this.keys.getSprintDurationKey(), PersistentDataType.INTEGER, n);
    }

    public void setSpear(ItemStack itemStack, boolean bl) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getSpearKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
            itemStack.setItemMeta(itemMeta);
        }
    }

    public boolean isSpear(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta()) {
            Byte by = (Byte)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getSpearKey(), PersistentDataType.BYTE);
            return by != null && by == 1;
        }
        return false;
    }

    public void setSpearSaveItem(Entity entity, ItemStack itemStack) {
        byte[] byArray = itemStack.serializeAsBytes();
        entity.getPersistentDataContainer().set(this.keys.getSpearSaveItemKey(), PersistentDataType.BYTE_ARRAY, byArray);
    }

    public ItemStack getSpearSaveItem(Entity entity) {
        byte[] byArray = (byte[])entity.getPersistentDataContainer().get(this.keys.getSpearSaveItemKey(), PersistentDataType.BYTE_ARRAY);
        return byArray == null ? null : ItemStack.deserializeBytes((byte[])byArray);
    }

    public void clearSpearSaveItem(Entity entity) {
        entity.getPersistentDataContainer().remove(this.keys.getSpearSaveItemKey());
    }

    public boolean hasSpearSaveItem(Entity entity) {
        return entity.getPersistentDataContainer().has(this.keys.getSpearSaveItemKey(), PersistentDataType.BYTE_ARRAY);
    }

    public boolean isUniqueWeapon(ItemStack itemStack) {
        return this.isYoguire(itemStack) || this.isYobami(itemStack) || this.isHeavyGreataxe(itemStack) || this.isRapier(itemStack) || this.isLance(itemStack) || this.isCypressStick(itemStack) || this.isWoodenBat(itemStack) || this.isMetalBat(itemStack) || this.isSpear(itemStack);
    }

    public void setShopNpc(Entity entity, boolean bl) {
        entity.getPersistentDataContainer().set(this.keys.getShopNpcKey(), PersistentDataType.BYTE, (byte)(bl ? 1 : 0));
    }

    public boolean isShopNpc(Entity entity) {
        Byte by = (Byte)entity.getPersistentDataContainer().get(this.keys.getShopNpcKey(), PersistentDataType.BYTE);
        return by != null && by == 1;
    }

    public void setShopItemId(ItemStack itemStack, String string) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.getPersistentDataContainer().set(this.keys.getShopItemKey(), PersistentDataType.STRING, string);
            itemStack.setItemMeta(itemMeta);
        }
    }

    public String getShopItemId(ItemStack itemStack) {
        return itemStack != null && itemStack.hasItemMeta() ? (String)itemStack.getItemMeta().getPersistentDataContainer().get(this.keys.getShopItemKey(), PersistentDataType.STRING) : null;
    }
}

