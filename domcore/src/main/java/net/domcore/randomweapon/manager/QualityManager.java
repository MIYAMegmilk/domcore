/*
 * Decompiled with CFR 0.152.
 */
package net.domcore.randomweapon.manager;

import java.util.Random;
import net.domcore.randomweapon.config.RandomWeaponConfig;
import net.domcore.randomweapon.model.WeaponQuality;

public final class QualityManager {
    private final RandomWeaponConfig config;
    private final Random random = new Random();

    public QualityManager(RandomWeaponConfig randomWeaponConfig) {
        this.config = randomWeaponConfig;
    }

    public WeaponQuality rollQuality() {
        double d = this.random.nextDouble();
        double d2 = 0.0;
        for (WeaponQuality weaponQuality : WeaponQuality.values()) {
            if (!(d <= (d2 += this.config.getQualityProbability(weaponQuality.name())))) continue;
            return weaponQuality;
        }
        return WeaponQuality.C;
    }
}

