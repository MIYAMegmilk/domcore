package net.domcore.randomweapon.op;

import java.util.EnumSet;
import java.util.Set;
import net.domcore.randomweapon.model.SpecialEffect;
import net.domcore.randomweapon.model.WeaponQuality;
import org.bukkit.inventory.ItemStack;

// OP鑑定GUIの一時状態。プレイヤーごとに1つ、確定/キャンセルで破棄する。
public final class OpAppraisalSession {
    private final ItemStack weapon;
    private WeaponQuality quality = WeaponQuality.C;
    private int bonusAttackDamage = 0;
    private int bonusDurability = 0;
    private double bonusAttackSpeed = 0.0;
    private final Set<SpecialEffect> effects = EnumSet.noneOf(SpecialEffect.class);
    private int effectPage = 0;

    public OpAppraisalSession(ItemStack weapon) {
        this.weapon = weapon;
    }

    public ItemStack weapon() {
        return this.weapon;
    }

    public WeaponQuality quality() {
        return this.quality;
    }

    public void setQuality(WeaponQuality quality) {
        this.quality = quality;
    }

    public int bonusAttackDamage() {
        return this.bonusAttackDamage;
    }

    public void setBonusAttackDamage(int value) {
        this.bonusAttackDamage = Math.max(0, Math.min(100, value));
    }

    public void addBonusAttackDamage(int delta) {
        this.setBonusAttackDamage(this.bonusAttackDamage + delta);
    }

    public int bonusDurability() {
        return this.bonusDurability;
    }

    public void setBonusDurability(int value) {
        this.bonusDurability = Math.max(0, Math.min(10000, value));
    }

    public void addBonusDurability(int delta) {
        this.setBonusDurability(this.bonusDurability + delta);
    }

    public double bonusAttackSpeed() {
        return this.bonusAttackSpeed;
    }

    public void setBonusAttackSpeed(double value) {
        double clamped = Math.max(-10.0, Math.min(10.0, value));
        // PDCManager 側の readStats と同じ丸め桁に合わせる（表示と保存の値がずれないように）。
        this.bonusAttackSpeed = Math.round(clamped * 100.0) / 100.0;
    }

    public void addBonusAttackSpeed(double delta) {
        this.setBonusAttackSpeed(this.bonusAttackSpeed + delta);
    }

    public Set<SpecialEffect> effects() {
        return this.effects;
    }

    public void addEffect(SpecialEffect effect) {
        this.effects.add(effect);
    }

    public void removeEffect(SpecialEffect effect) {
        this.effects.remove(effect);
    }

    public void toggleEffect(SpecialEffect effect) {
        if (!this.effects.remove(effect)) {
            this.effects.add(effect);
        }
    }

    public boolean containsEffect(SpecialEffect effect) {
        return this.effects.contains(effect);
    }

    public int effectPage() {
        return this.effectPage;
    }

    public void setEffectPage(int effectPage) {
        this.effectPage = Math.max(0, effectPage);
    }
}
