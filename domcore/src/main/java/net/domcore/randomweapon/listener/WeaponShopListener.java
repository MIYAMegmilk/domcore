/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Sound
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.HumanEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityTransformEvent
 *  org.bukkit.event.inventory.ClickType
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryCreativeEvent
 *  org.bukkit.event.inventory.InventoryDragEvent
 *  org.bukkit.event.player.PlayerInteractEntityEvent
 *  org.bukkit.inventory.EquipmentSlot
 *  org.bukkit.inventory.ItemStack
 */
package net.domcore.randomweapon.listener;

import net.domcore.randomweapon.api.AppraisalEconomy;
import net.domcore.randomweapon.config.RandomWeaponConfig;
import net.domcore.randomweapon.gui.WeaponShopInventory;
import net.domcore.randomweapon.gui.WeaponShopInventoryHolder;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.manager.RandomWeaponManager;
import net.domcore.randomweapon.model.UniqueWeapon;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public final class WeaponShopListener
implements Listener {
    private final PDCManager pdcManager;
    private final AppraisalEconomy economy;
    private final RandomWeaponManager weaponManager;
    private final RandomWeaponConfig config;

    public WeaponShopListener(PDCManager pDCManager, AppraisalEconomy appraisalEconomy, RandomWeaponManager randomWeaponManager, RandomWeaponConfig randomWeaponConfig) {
        this.pdcManager = pDCManager;
        this.economy = appraisalEconomy;
        this.weaponManager = randomWeaponManager;
        this.config = randomWeaponConfig;
    }

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent playerInteractEntityEvent) {
        if (playerInteractEntityEvent.getRightClicked().getType() == EntityType.VILLAGER && this.pdcManager.isShopNpc(playerInteractEntityEvent.getRightClicked())) {
            playerInteractEntityEvent.setCancelled(true);
            if (playerInteractEntityEvent.getHand() == EquipmentSlot.HAND) {
                Player player = playerInteractEntityEvent.getPlayer();
                if (!this.config.isWeaponShopEnabled()) {
                    player.sendMessage("\u00a7c\u6b66\u5668\u5546\u4eba\u306f\u73fe\u5728\u5e97\u3058\u307e\u3044\u3057\u3066\u3044\u307e\u3059\u3002");
                } else {
                    new WeaponShopInventory(this.weaponManager, this.config, this.pdcManager).open(player);
                }
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent entityDamageEvent) {
        if (entityDamageEvent.getEntityType() == EntityType.VILLAGER && this.pdcManager.isShopNpc(entityDamageEvent.getEntity())) {
            entityDamageEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onTransform(EntityTransformEvent entityTransformEvent) {
        if (this.pdcManager.isShopNpc(entityTransformEvent.getEntity())) {
            entityTransformEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent inventoryDragEvent) {
        if (inventoryDragEvent.getInventory().getHolder() instanceof WeaponShopInventoryHolder) {
            inventoryDragEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent inventoryClickEvent) {
        if (inventoryClickEvent.getInventory().getHolder() instanceof WeaponShopInventoryHolder) {
            inventoryClickEvent.setCancelled(true);
            if (inventoryClickEvent.getClick() == ClickType.DOUBLE_CLICK || inventoryClickEvent instanceof InventoryCreativeEvent || !inventoryClickEvent.getClick().isLeftClick() && !inventoryClickEvent.getClick().isRightClick()) {
                return;
            }
            HumanEntity humanEntity = inventoryClickEvent.getWhoClicked();
            if (humanEntity instanceof Player) {
                UniqueWeapon uniqueWeapon;
                Player player = (Player)humanEntity;
                // 逆コンパイラが humanEntity へ ItemStack を代入していたので、別変数に分離した。
                // 元のバイトコードでも同じスロットを使い回していただけで、意味は「クリックされたアイテム」。
                ItemStack clickedItem;
                if (inventoryClickEvent.getRawSlot() >= 0 && inventoryClickEvent.getRawSlot() < 27 && (uniqueWeapon = UniqueWeapon.byId(this.pdcManager.getShopItemId(clickedItem = inventoryClickEvent.getCurrentItem()))) != null) {
                    this.buy(player, uniqueWeapon);
                }
            }
        }
    }

    private void buy(Player player, UniqueWeapon uniqueWeapon) {
        if (!this.config.isWeaponShopEnabled()) {
            player.sendMessage("\u00a7c\u6b66\u5668\u5546\u4eba\u306f\u73fe\u5728\u5e97\u3058\u307e\u3044\u3057\u3066\u3044\u307e\u3059\u3002");
        } else {
            double d = this.config.getShopPrice(uniqueWeapon.getId(), uniqueWeapon.getDefaultPrice());
            if (!(d <= 0.0 || Double.isNaN(d) || Double.isInfinite(d))) {
                if (!this.economy.isEnabled()) {
                    player.sendMessage("\u00a7c\u7d4c\u6e08\u30d7\u30e9\u30b0\u30a4\u30f3\u304c\u898b\u3064\u304b\u3089\u306a\u3044\u305f\u3081\u8cfc\u5165\u3067\u304d\u307e\u305b\u3093\u3002");
                } else if (player.getInventory().firstEmpty() == -1) {
                    player.sendMessage("\u00a7c\u30a4\u30f3\u30d9\u30f3\u30c8\u30ea\u306b\u7a7a\u304d\u304c\u3042\u308a\u307e\u305b\u3093\u3002");
                } else if (!this.economy.hasMoney(player, d)) {
                    player.sendMessage("\u00a7c\u304a\u91d1\u304c\u8db3\u308a\u307e\u305b\u3093\u3002\uff08\u5fc5\u8981: " + String.format("%,d", (long)d) + "\u5186\uff09");
                } else if (!this.economy.withdraw(player, d)) {
                    player.sendMessage("\u00a7c\u652f\u6255\u3044\u306b\u5931\u6557\u3057\u307e\u3057\u305f\u3002\u6642\u9593\u3092\u304a\u3044\u3066\u8a66\u3057\u3066\u304f\u3060\u3055\u3044\u3002");
                } else {
                    ItemStack itemStack2 = uniqueWeapon.create(this.weaponManager);
                    player.getInventory().addItem(new ItemStack[]{itemStack2}).values().forEach(itemStack -> player.getWorld().dropItemNaturally(player.getLocation(), itemStack));
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_YES, 1.0f, 1.0f);
                    player.sendMessage("\u00a7a\u300c" + uniqueWeapon.getDisplayName() + "\u300d\u3092\u8cfc\u5165\u3057\u307e\u3057\u305f\u3002\u00a77(-" + String.format("%,d", (long)d) + "\u5186)");
                }
            } else {
                player.sendMessage("\u00a7c\u3053\u306e\u6b66\u5668\u306f\u73fe\u5728\u8ca9\u58f2\u3057\u3066\u3044\u307e\u305b\u3093\u3002");
            }
        }
    }
}

