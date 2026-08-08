/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.Sound
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.ClickType
 *  org.bukkit.event.inventory.InventoryAction
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryCloseEvent
 *  org.bukkit.event.inventory.InventoryDragEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.plugin.Plugin
 */
package net.domcore.randomweapon.listener;

import java.util.Iterator;
import net.domcore.randomweapon.api.AppraisalEconomy;
import net.domcore.randomweapon.config.RandomWeaponConfig;
import net.domcore.randomweapon.gui.AppraisalInventory;
import net.domcore.randomweapon.gui.AppraisalInventoryHolder;
import net.domcore.randomweapon.manager.AppraisalManager;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.manager.RandomWeaponManager;
import net.domcore.randomweapon.model.SpecialEffect;
import net.domcore.randomweapon.model.WeaponStats;
import net.domcore.randomweapon.op.OpAppraisalGui;
import net.domcore.randomweapon.task.AppraisalProcessTask;
import net.domcore.randomweapon.util.FireworkFactory;
import net.domcore.randomweapon.util.WeaponTypeUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public final class AppraisalGuiListener
implements Listener {
    private final PDCManager pdcManager;
    private final AppraisalEconomy economy;
    private final AppraisalManager appraisalManager;
    private final RandomWeaponManager weaponManager;
    private final RandomWeaponConfig config;
    private final Plugin plugin;
    private final OpAppraisalGui opAppraisalGui;

    public AppraisalGuiListener(PDCManager pDCManager, AppraisalEconomy appraisalEconomy, AppraisalManager appraisalManager, RandomWeaponManager randomWeaponManager, RandomWeaponConfig randomWeaponConfig, Plugin plugin, OpAppraisalGui opAppraisalGui) {
        this.pdcManager = pDCManager;
        this.economy = appraisalEconomy;
        this.appraisalManager = appraisalManager;
        this.weaponManager = randomWeaponManager;
        this.config = randomWeaponConfig;
        this.plugin = plugin;
        this.opAppraisalGui = opAppraisalGui;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent inventoryClickEvent) {
        if (inventoryClickEvent.getInventory().getHolder() instanceof AppraisalInventoryHolder) {
            if ((inventoryClickEvent.getClick() == ClickType.NUMBER_KEY || inventoryClickEvent.getClick() == ClickType.SWAP_OFFHAND) && inventoryClickEvent.getRawSlot() < 27) {
                inventoryClickEvent.setCancelled(true);
            } else {
                ItemStack itemStack;
                Inventory inventory = inventoryClickEvent.getInventory();
                Player player = (Player)inventoryClickEvent.getWhoClicked();
                int n = inventoryClickEvent.getRawSlot();
                ItemStack itemStack2 = inventoryClickEvent.getCurrentItem();
                if (inventoryClickEvent.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY) {
                    if (inventoryClickEvent.getRawSlot() < 27) {
                        if (inventoryClickEvent.getRawSlot() == 13) {
                            if (itemStack2 != null && itemStack2.getType() != Material.AIR) {
                                if (player.getInventory().addItem(new ItemStack[]{itemStack2}).isEmpty()) {
                                    inventory.setItem(13, null);
                                } else {
                                    player.sendMessage("\u00a7c\u30a4\u30f3\u30d9\u30f3\u30c8\u30ea\u304c\u6e80\u676f\u3067\u3059\u3002");
                                }
                            }
                            inventoryClickEvent.setCancelled(true);
                        } else {
                            inventoryClickEvent.setCancelled(true);
                        }
                    } else {
                        ItemStack itemStack3;
                        if (itemStack2 != null && this.canAppraise(itemStack2) && ((itemStack3 = inventory.getItem(13)) == null || itemStack3.getType() == Material.AIR)) {
                            inventory.setItem(13, itemStack2.clone());
                            itemStack2.setAmount(0);
                        }
                        inventoryClickEvent.setCancelled(true);
                    }
                } else if (n < 27 && n != 13) {
                    inventoryClickEvent.setCancelled(true);
                    if (n == 19) {
                        this.handleStart(player, inventory, false);
                    }
                    if (n == 22) {
                        this.handleStart(player, inventory, true);
                    }
                    if (n == 25) {
                        player.closeInventory();
                    }
                    if (n == AppraisalInventory.SLOT_OP && player.hasPermission("domcore.admin")) {
                        this.handleOpStart(player, inventory);
                    }
                } else if (n == 13 && (itemStack = inventoryClickEvent.getCursor()) != null && itemStack.getType() != Material.AIR && !this.canAppraise(itemStack)) {
                    inventoryClickEvent.setCancelled(true);
                }
            }
        }
    }

    private boolean canAppraise(ItemStack itemStack) {
        return WeaponTypeUtil.isAppraisable(itemStack.getType()) && !this.pdcManager.isIdentified(itemStack) && !this.pdcManager.isUniqueWeapon(itemStack);
    }

    private void handleStart(Player player, Inventory inventory, boolean bl) {
        ItemStack itemStack = inventory.getItem(13);
        if (itemStack != null && !itemStack.getType().isAir() && this.canAppraise(itemStack)) {
            double d = this.config.getAppraisalCost();
            if (!this.economy.isEnabled() && this.config.isEconomyRequired()) {
                player.sendMessage("\u00a7c\u7d4c\u6e08\u30d7\u30e9\u30b0\u30a4\u30f3\u304c\u898b\u3064\u304b\u3089\u306a\u3044\u305f\u3081\u9451\u5b9a\u3067\u304d\u307e\u305b\u3093\u3002");
            } else if (this.economy.isEnabled() && !this.economy.hasMoney(player, d)) {
                player.sendMessage("\u00a7c\u304a\u91d1\u304c\u8db3\u308a\u307e\u305b\u3093\u3002\uff08\u5fc5\u8981: " + String.format("%,d", (long)d) + "\u5186\uff09");
            } else if (this.economy.isEnabled() && d > 0.0 && !this.economy.withdraw(player, d)) {
                player.sendMessage("\u00a7c\u652f\u6255\u3044\u306b\u5931\u6557\u3057\u307e\u3057\u305f\u3002\u6642\u9593\u3092\u304a\u3044\u3066\u8a66\u3057\u3066\u304f\u3060\u3055\u3044\u3002");
            } else {
                ItemStack itemStack2 = itemStack.clone();
                if (bl) {
                    WeaponStats weaponStats = this.appraisalManager.rollAppraisal(itemStack2.getType());
                    this.weaponManager.applyFinalStats(itemStack2, weaponStats);
                    inventory.setItem(13, itemStack2);
                    player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.5f);
                    if (this.config.isFireworkEnabled()) {
                        new FireworkFactory().spawn(player.getLocation(), weaponStats.quality());
                    }
                    for (SpecialEffect specialEffect : weaponStats.specialEffects()) {
                        if (!specialEffect.isRare()) continue;
                        Bukkit.broadcast((Component)Component.text((String)("\u00a7e\u00a7l[!] \u00a7f" + player.getName() + " \u3055\u3093\u304c\u6975\u3081\u3066\u7a00\u306a\u7279\u6b8a\u52b9\u679c\u3010\u00a7b\u00a7l" + specialEffect.getDisplayName() + "\u00a7f\u3011\u3092\u53b3\u9078\u3057\u307e\u3057\u305f\uff01")));
                    }
                } else {
                    inventory.setItem(13, null);
                    player.closeInventory();
                    double d2 = this.economy.isEnabled() && d > 0.0 ? d : 0.0;
                    new AppraisalProcessTask(player, itemStack2, this.appraisalManager, this.weaponManager, this.pdcManager, this.config, this.economy, d2).runTaskTimer(this.plugin, 0L, 1L);
                }
            }
        }
    }

    private void handleOpStart(Player player, Inventory inventory) {
        ItemStack itemStack = inventory.getItem(13);
        if (itemStack != null && !itemStack.getType().isAir() && this.canAppraise(itemStack)) {
            // onInventoryCloseでの残存返却と二重にならないよう、先にGUIから取り除いてから引き渡す。
            inventory.setItem(13, null);
            this.opAppraisalGui.startSession(player, itemStack.clone());
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent inventoryDragEvent) {
        if (inventoryDragEvent.getInventory().getHolder() instanceof AppraisalInventoryHolder) {
            Iterator iterator = inventoryDragEvent.getRawSlots().iterator();
            while (iterator.hasNext()) {
                int n = (Integer)iterator.next();
                if (n >= 27) continue;
                ItemStack itemStack = inventoryDragEvent.getOldCursor();
                if (n == 13 && inventoryDragEvent.getRawSlots().size() <= 1 && this.canAppraise(itemStack)) continue;
                inventoryDragEvent.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent inventoryCloseEvent) {
        ItemStack itemStack;
        if (inventoryCloseEvent.getInventory().getHolder() instanceof AppraisalInventoryHolder && (itemStack = inventoryCloseEvent.getInventory().getItem(13)) != null && itemStack.getType() != Material.AIR) {
            for (ItemStack itemStack2 : inventoryCloseEvent.getPlayer().getInventory().addItem(new ItemStack[]{itemStack}).values()) {
                inventoryCloseEvent.getPlayer().getWorld().dropItemNaturally(inventoryCloseEvent.getPlayer().getLocation(), itemStack2);
            }
        }
    }
}

