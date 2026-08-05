/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.Villager
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityTransformEvent
 *  org.bukkit.event.player.PlayerInteractEntityEvent
 *  org.bukkit.inventory.EquipmentSlot
 */
package net.domcore.randomweapon.listener;

import net.domcore.randomweapon.gui.AppraisalInventory;
import net.domcore.randomweapon.manager.PDCManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

public final class AppraiserVillagerListener
implements Listener {
    private final PDCManager pdcManager;

    public AppraiserVillagerListener(PDCManager pDCManager) {
        this.pdcManager = pDCManager;
    }

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent playerInteractEntityEvent) {
        if (playerInteractEntityEvent.getHand() == EquipmentSlot.HAND && playerInteractEntityEvent.getRightClicked().getType() == EntityType.VILLAGER) {
            String string;
            Component component;
            Villager villager = (Villager)playerInteractEntityEvent.getRightClicked();
            boolean bl = this.pdcManager.isAppraiserNpc((Entity)villager);
            if (!bl && (component = villager.customName()) != null && (string = PlainTextComponentSerializer.plainText().serialize(component)).contains("\u9451\u5b9a\u58eb")) {
                bl = true;
            }
            if (bl) {
                playerInteractEntityEvent.setCancelled(true);
                new AppraisalInventory().open(playerInteractEntityEvent.getPlayer());
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent entityDamageEvent) {
        if (entityDamageEvent.getEntityType() == EntityType.VILLAGER && this.pdcManager.isAppraiserNpc(entityDamageEvent.getEntity())) {
            entityDamageEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onTransform(EntityTransformEvent entityTransformEvent) {
        if (this.pdcManager.isAppraiserNpc(entityTransformEvent.getEntity())) {
            entityTransformEvent.setCancelled(true);
        }
    }
}

