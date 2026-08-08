package net.domcore.randomweapon.op;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

// タイトル文字列やスロット位置だけでの判定は複製バグの元になるため、holderで判定する。
public final class OpQualityStatsInventoryHolder implements InventoryHolder {
    private final OpAppraisalSession session;
    private Inventory inventory;

    public OpQualityStatsInventoryHolder(OpAppraisalSession session) {
        this.session = session;
    }

    public OpAppraisalSession session() {
        return this.session;
    }

    @NotNull
    public Inventory getInventory() {
        return this.inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }
}
