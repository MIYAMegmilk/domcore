/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.plugin.java.JavaPlugin
 */
package net.domcore;

import net.domcore.randomweapon.RandomWeaponModule;
import org.bukkit.plugin.java.JavaPlugin;

public final class DomCorePlugin
extends JavaPlugin {
    private RandomWeaponModule randomWeaponModule;

    public void onEnable() {
        this.saveDefaultConfig();
        this.randomWeaponModule = new RandomWeaponModule(this);
        this.randomWeaponModule.enable();
    }

    public void onDisable() {
        if (this.randomWeaponModule != null) {
            this.randomWeaponModule.disable();
        }
    }
}

