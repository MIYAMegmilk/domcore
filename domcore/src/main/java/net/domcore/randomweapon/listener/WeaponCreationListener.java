/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDeathEvent
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.inventory.ItemStack
 */
package net.domcore.randomweapon.listener;

import net.domcore.randomweapon.manager.LoreManager;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.util.WeaponTypeUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

public final class WeaponCreationListener
implements Listener {
    private final PDCManager pdcManager;
    private final LoreManager loreManager;

    public WeaponCreationListener(PDCManager pDCManager, LoreManager loreManager) {
        this.pdcManager = pDCManager;
        this.loreManager = loreManager;
    }

    @EventHandler(ignoreCancelled=true)
    public void onMobDrop(EntityDeathEvent entityDeathEvent) {
        if (!(entityDeathEvent instanceof PlayerDeathEvent)) {
            for (ItemStack itemStack : entityDeathEvent.getDrops()) {
                if (!WeaponTypeUtil.isWeapon(itemStack.getType()) || this.pdcManager.isIdentified(itemStack)) continue;
                this.pdcManager.setIdentified(itemStack, false);
                this.loreManager.applyUnidentifiedLore(itemStack);
            }
        }
    }
}

