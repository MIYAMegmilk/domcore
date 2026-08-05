/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.Sound
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.player.PlayerInteractAtEntityEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.inventory.EquipmentSlot
 *  org.bukkit.inventory.ItemStack
 */
package net.domcore.randomweapon.listener;

import net.domcore.DomCorePlugin;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.manager.SandbagManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public final class SandbagListener
implements Listener {
    private final PDCManager pdcManager;
    private final SandbagManager sandbagManager;
    private final DomCorePlugin plugin;

    public SandbagListener(PDCManager pDCManager, SandbagManager sandbagManager, DomCorePlugin domCorePlugin) {
        this.pdcManager = pDCManager;
        this.sandbagManager = sandbagManager;
        this.plugin = domCorePlugin;
    }

    @EventHandler
    public void onPlayerPlaceSandbag(PlayerInteractEvent playerInteractEvent) {
        if (playerInteractEvent.getHand() == EquipmentSlot.HAND && playerInteractEvent.getAction() == Action.RIGHT_CLICK_BLOCK && playerInteractEvent.getItem() != null && this.pdcManager.isSandbagItem(playerInteractEvent.getItem())) {
            Player player = playerInteractEvent.getPlayer();
            Location location = playerInteractEvent.getClickedBlock().getRelative(playerInteractEvent.getBlockFace()).getLocation();
            location.setYaw(player.getLocation().getYaw());
            location.setPitch(0.0f);
            ArmorStand armorStand = (ArmorStand)player.getWorld().spawnEntity(location, EntityType.ARMOR_STAND);
            armorStand.setInvisible(false);
            armorStand.setInvulnerable(false);
            armorStand.setGravity(false);
            armorStand.setArms(true);
            armorStand.setBasePlate(true);
            armorStand.setCustomNameVisible(true);
            this.pdcManager.setSandbagEntity((Entity)armorStand, true);
            this.pdcManager.setSandbagTotalDamage((Entity)armorStand, 0.0);
            armorStand.customName((Component)Component.text((String)"\u00a7a\u30b5\u30f3\u30c9\u30d0\u30c3\u30b0 \u00a77[\u30c0\u30e1\u30fc\u30b8: 0.0]"));
            player.getInventory().getItemInMainHand().subtract(1);
            playerInteractEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerRemoveSandbag(PlayerInteractAtEntityEvent playerInteractAtEntityEvent) {
        // 逆コンパイラが entity という1つの変数に「右クリックされた Entity」と
        // 「クリックした Player」を同居させていたので分離した。判定の順序は元のままにしてある。
        Entity clicked = playerInteractAtEntityEvent.getRightClicked();
        if (clicked instanceof ArmorStand) {
            ArmorStand armorStand = (ArmorStand)clicked;
            Player player = playerInteractAtEntityEvent.getPlayer();
            if (this.pdcManager.isSandbagEntity(armorStand) && player.isSneaking()
                    && player.getInventory().getItemInMainHand().getType() == Material.AIR) {
                ItemStack itemStack = this.sandbagManager.createSandbagItem();
                if (!player.getInventory().addItem(new ItemStack[]{itemStack}).isEmpty()) {
                    player.getWorld().dropItemNaturally(armorStand.getLocation(), itemStack);
                }
                armorStand.remove();
                player.playSound(armorStand.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.5f);
                playerInteractAtEntityEvent.setCancelled(true);
            }
        }
    }
}

