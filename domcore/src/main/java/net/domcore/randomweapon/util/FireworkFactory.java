/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Color
 *  org.bukkit.FireworkEffect
 *  org.bukkit.FireworkEffect$Builder
 *  org.bukkit.FireworkEffect$Type
 *  org.bukkit.Location
 *  org.bukkit.entity.Firework
 *  org.bukkit.inventory.meta.FireworkMeta
 */
package net.domcore.randomweapon.util;

import net.domcore.randomweapon.model.WeaponQuality;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.Firework;
import org.bukkit.inventory.meta.FireworkMeta;

public final class FireworkFactory {
    public void spawn(Location location, WeaponQuality weaponQuality) {
        Firework firework = (Firework)location.getWorld().spawn(location, Firework.class);
        FireworkMeta fireworkMeta = firework.getFireworkMeta();
        FireworkEffect.Builder builder = FireworkEffect.builder();
        switch (weaponQuality) {
            case C: {
                builder.withColor(Color.WHITE);
                break;
            }
            case B: {
                builder.withColor(Color.GREEN);
                break;
            }
            case A: {
                builder.withColor(Color.BLUE);
                break;
            }
            case S: {
                builder.withColor(Color.PURPLE);
                break;
            }
            case SS: {
                builder.withColor(Color.YELLOW).withTrail();
                break;
            }
            case SSS: {
                builder.withColor(new Color[]{Color.YELLOW, Color.PURPLE, Color.WHITE}).with(FireworkEffect.Type.BALL_LARGE).withTrail().withFlicker();
            }
        }
        fireworkMeta.addEffect(builder.build());
        fireworkMeta.setPower(1);
        firework.setFireworkMeta(fireworkMeta);
        if (weaponQuality == WeaponQuality.SSS) {
            location.getWorld().strikeLightningEffect(location);
        }
    }
}

