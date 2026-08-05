/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.milkbowl.vault.economy.Economy
 *  net.milkbowl.vault.economy.EconomyResponse
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.RegisteredServiceProvider
 */
package net.domcore.randomweapon.api;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public final class AppraisalEconomy {
    private static Economy econ = null;
    private static long lastSetupAttempt = 0L;

    public AppraisalEconomy() {
        this.setup();
    }

    private void setup() {
        RegisteredServiceProvider registeredServiceProvider;
        if (Bukkit.getPluginManager().getPlugin("Vault") != null && (registeredServiceProvider = Bukkit.getServicesManager().getRegistration(Economy.class)) != null) {
            econ = (Economy)registeredServiceProvider.getProvider();
        }
    }

    private Economy provider() {
        long l;
        if (econ == null && (l = System.currentTimeMillis()) - lastSetupAttempt >= 5000L) {
            lastSetupAttempt = l;
            this.setup();
        }
        return econ;
    }

    public boolean hasMoney(Player player, double d) {
        Economy economy = this.provider();
        return economy != null && economy.has((OfflinePlayer)player, d);
    }

    public boolean withdraw(Player player, double d) {
        Economy economy = this.provider();
        if (economy == null) {
            return false;
        }
        EconomyResponse economyResponse = economy.withdrawPlayer((OfflinePlayer)player, d);
        return economyResponse != null && economyResponse.transactionSuccess();
    }

    public boolean deposit(Player player, double d) {
        Economy economy = this.provider();
        if (economy == null) {
            return false;
        }
        EconomyResponse economyResponse = economy.depositPlayer((OfflinePlayer)player, d);
        return economyResponse != null && economyResponse.transactionSuccess();
    }

    public boolean isEnabled() {
        return this.provider() != null;
    }
}

