/*
 * Decompiled with CFR 0.152.
 */
package net.domcore.randomweapon.model;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.domcore.randomweapon.model.SpecialEffect;
import net.domcore.randomweapon.model.WeaponQuality;

public record WeaponStats(UUID weaponId, WeaponQuality quality, int bonusAttackDamage, int bonusDurability, double bonusAttackSpeed, Set<SpecialEffect> specialEffects) {
    public boolean hasNoSpecialEffects() {
        return this.specialEffects == null || this.specialEffects.isEmpty();
    }

    public String serialize() {
        String string = this.specialEffects != null && !this.specialEffects.isEmpty() ? this.specialEffects.stream().map(Enum::name).collect(Collectors.joining(";")) : "NONE";
        return String.format("%s,%s,%d,%d,%.4f,%s", this.weaponId.toString(), this.quality.name(), this.bonusAttackDamage, this.bonusDurability, this.bonusAttackSpeed, string);
    }
}

