package net.domcore.randomweapon.op;

import net.domcore.randomweapon.model.SpecialEffect;
import net.domcore.randomweapon.model.WeaponQuality;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;

public final class OpAppraisalListener implements Listener {
    private final OpAppraisalGui opAppraisalGui;

    public OpAppraisalListener(OpAppraisalGui opAppraisalGui) {
        this.opAppraisalGui = opAppraisalGui;
    }

    @EventHandler
    public void onQualityStatsClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof OpQualityStatsInventoryHolder holder)) {
            return;
        }
        // アイテムの持ち出し・複製を防ぐため、判定より先に必ずキャンセルする。
        event.setCancelled(true);
        Player player = (Player) event.getWhoClicked();
        // セッション開始後に権限が失われた(deop等)場合でも確定できてしまわないよう、操作の都度確認する。
        if (!player.hasPermission("domcore.admin")) {
            this.opAppraisalGui.cancelSession(player);
            return;
        }
        OpAppraisalSession session = holder.session();
        Inventory inventory = event.getInventory();
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= inventory.getSize()) {
            return;
        }
        WeaponQuality quality = OpAppraisalGui.qualityForSlot(slot);
        if (quality != null) {
            session.setQuality(quality);
            this.opAppraisalGui.refreshStatsScreen(inventory, session);
            return;
        }
        if (slot == OpAppraisalGui.SLOT_ATTACK_DAMAGE) {
            session.addBonusAttackDamage(this.deltaFor(event.getClick(), 1, 10));
            this.opAppraisalGui.refreshStatsScreen(inventory, session);
            return;
        }
        if (slot == OpAppraisalGui.SLOT_DURABILITY) {
            session.addBonusDurability(this.deltaFor(event.getClick(), 10, 100));
            this.opAppraisalGui.refreshStatsScreen(inventory, session);
            return;
        }
        if (slot == OpAppraisalGui.SLOT_ATTACK_SPEED) {
            session.addBonusAttackSpeed(this.rawDeltaFor(event.getClick(), 0.05, 0.5));
            this.opAppraisalGui.refreshStatsScreen(inventory, session);
            return;
        }
        if (slot == OpAppraisalGui.SLOT_STATS_CANCEL) {
            this.opAppraisalGui.cancelSession(player);
            return;
        }
        if (slot == OpAppraisalGui.SLOT_STATS_NEXT) {
            this.opAppraisalGui.openEffectsScreen(player, session);
        }
    }

    @EventHandler
    public void onEffectsClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof OpEffectsInventoryHolder holder)) {
            return;
        }
        event.setCancelled(true);
        Player player = (Player) event.getWhoClicked();
        if (!player.hasPermission("domcore.admin")) {
            this.opAppraisalGui.cancelSession(player);
            return;
        }
        OpAppraisalSession session = holder.session();
        Inventory inventory = event.getInventory();
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= inventory.getSize()) {
            return;
        }
        if (slot < 45) {
            SpecialEffect[] effects = SpecialEffect.values();
            int index = session.effectPage() * 45 + slot;
            if (index < effects.length) {
                session.toggleEffect(effects[index]);
                this.opAppraisalGui.refreshEffectsScreen(inventory, session);
            }
            return;
        }
        if (slot == OpAppraisalGui.SLOT_EFFECTS_PREV_PAGE) {
            if (session.effectPage() > 0) {
                session.setEffectPage(session.effectPage() - 1);
                this.opAppraisalGui.refreshEffectsScreen(inventory, session);
            }
            return;
        }
        if (slot == OpAppraisalGui.SLOT_EFFECTS_NEXT_PAGE) {
            int lastPage = (SpecialEffect.values().length - 1) / 45;
            if (session.effectPage() < lastPage) {
                session.setEffectPage(session.effectPage() + 1);
                this.opAppraisalGui.refreshEffectsScreen(inventory, session);
            }
            return;
        }
        if (slot == OpAppraisalGui.SLOT_EFFECTS_BACK) {
            this.opAppraisalGui.openStatsScreen(player, session);
            return;
        }
        if (slot == OpAppraisalGui.SLOT_EFFECTS_CONFIRM) {
            this.opAppraisalGui.finalizeAndApply(player, session);
            return;
        }
        if (slot == OpAppraisalGui.SLOT_EFFECTS_CANCEL) {
            this.opAppraisalGui.cancelSession(player);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof OpQualityStatsInventoryHolder || event.getInventory().getHolder() instanceof OpEffectsInventoryHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        boolean isOpScreen = event.getInventory().getHolder() instanceof OpQualityStatsInventoryHolder || event.getInventory().getHolder() instanceof OpEffectsInventoryHolder;
        if (!isOpScreen) {
            return;
        }
        Player player = (Player) event.getPlayer();
        // 確定/キャンセルは呼び出し内で先にセッションを外してからcloseInventory()するため、
        // ここでセッションが残っているのはEscキー等で経由せずに閉じたケースのみ。
        if (this.opAppraisalGui.sessions().containsKey(player.getUniqueId()) && !this.opAppraisalGui.isSwitchingScreens(player.getUniqueId())) {
            this.opAppraisalGui.cancelSession(player);
        }
    }

    private int deltaFor(ClickType click, double small, double large) {
        return (int) this.rawDeltaFor(click, small, large);
    }

    private double rawDeltaFor(ClickType click, double small, double large) {
        return switch (click) {
            case SHIFT_LEFT -> large;
            case LEFT -> small;
            case SHIFT_RIGHT -> -large;
            case RIGHT -> -small;
            default -> 0.0;
        };
    }
}
