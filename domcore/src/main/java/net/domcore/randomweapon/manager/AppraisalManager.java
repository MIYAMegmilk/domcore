/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 */
package net.domcore.randomweapon.manager;

import java.util.Set;
import java.util.UUID;
import net.domcore.randomweapon.manager.EffectManager;
import net.domcore.randomweapon.manager.QualityManager;
import net.domcore.randomweapon.manager.StatManager;
import net.domcore.randomweapon.model.SpecialEffect;
import net.domcore.randomweapon.model.WeaponQuality;
import net.domcore.randomweapon.model.WeaponStats;
import net.domcore.randomweapon.util.WeaponTypeUtil;
import org.bukkit.Material;

public final class AppraisalManager {
    private final QualityManager qualityManager;
    private final StatManager statManager;
    private final EffectManager effectManager;

    public AppraisalManager(QualityManager qualityManager, StatManager statManager, EffectManager effectManager) {
        this.qualityManager = qualityManager;
        this.statManager = statManager;
        this.effectManager = effectManager;
    }

    public WeaponStats rollAppraisal(Material material) {
        WeaponQuality weaponQuality = this.qualityManager.rollQuality();
        return this.rollAppraisalWithFixedQuality(material, weaponQuality);
    }

    public WeaponStats rollAppraisalWithFixedQuality(Material material, WeaponQuality weaponQuality) {
        int n = 0;
        double d = 0.0;
        if (WeaponTypeUtil.isWeapon(material)) {
            n = this.statManager.rollBonusAttackDamage(material, weaponQuality);
            d = this.statManager.rollBonusAttackSpeed(material, weaponQuality);
        } else if (WeaponTypeUtil.isArmor(material)) {
            n = this.statManager.rollArmorDefense(weaponQuality);
        } else if (WeaponTypeUtil.isTool(material)) {
            n = this.statManager.rollToolMiningSpeed(weaponQuality);
        } else if (WeaponTypeUtil.isRanged(material)) {
            n = this.statManager.rollRangedSpeed(material, weaponQuality);
        }
        int n2 = this.statManager.rollBonusDurability(material, weaponQuality);
        Set<SpecialEffect> set = this.effectManager.rollSpecialEffects(material);
        return new WeaponStats(UUID.randomUUID(), weaponQuality, n, n2, d, set);
    }
}

