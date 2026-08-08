/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Listener
 *  org.bukkit.inventory.InventoryHolder
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.PluginManager
 */
package net.domcore.randomweapon;

import java.util.ArrayList;
import java.util.List;
import net.domcore.DomCorePlugin;
import net.domcore.randomweapon.api.AppraisalEconomy;
import net.domcore.randomweapon.command.AppraisalAdminCommand;
import net.domcore.randomweapon.command.DomCoreCommand;
import net.domcore.randomweapon.command.GiveWeaponSubCommand;
import net.domcore.randomweapon.command.StatsSubCommand;
import net.domcore.randomweapon.config.RandomWeaponConfig;
import net.domcore.randomweapon.gui.AppraisalInventoryHolder;
import net.domcore.randomweapon.gui.WeaponShopInventoryHolder;
import net.domcore.randomweapon.listener.AppraisalGuiListener;
import net.domcore.randomweapon.listener.AppraiserVillagerListener;
import net.domcore.randomweapon.listener.ArmorEffectListener;
import net.domcore.randomweapon.listener.CraftingListener;
import net.domcore.randomweapon.listener.DamageListener;
import net.domcore.randomweapon.listener.KillListener;
import net.domcore.randomweapon.listener.RangedEffectListener;
import net.domcore.randomweapon.listener.SandbagListener;
import net.domcore.randomweapon.listener.ToolEffectListener;
import net.domcore.randomweapon.listener.WeaponCreationListener;
import net.domcore.randomweapon.listener.WeaponShopListener;
import net.domcore.randomweapon.manager.AppraisalManager;
import net.domcore.randomweapon.manager.EffectManager;
import net.domcore.randomweapon.manager.LoreManager;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.manager.QualityManager;
import net.domcore.randomweapon.manager.RandomWeaponManager;
import net.domcore.randomweapon.manager.SandbagManager;
import net.domcore.randomweapon.manager.StatManager;
import net.domcore.randomweapon.op.OpAppraisalGui;
import net.domcore.randomweapon.op.OpAppraisalListener;
import net.domcore.randomweapon.op.OpEffectsInventoryHolder;
import net.domcore.randomweapon.op.OpQualityStatsInventoryHolder;
import net.domcore.randomweapon.task.AppraisalProcessTask;
import net.domcore.randomweapon.util.NamespacedKeys;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;

public final class RandomWeaponModule {
    private final DomCorePlugin plugin;
    private RandomWeaponConfig config;
    private RandomWeaponManager randomWeaponManager;
    private PDCManager pdcManager;
    private AppraisalManager appraisalManager;
    private AppraisalEconomy appraisalEconomy;
    private LoreManager loreManager;
    private SandbagManager sandbagManager;
    private OpAppraisalGui opAppraisalGui;

    public RandomWeaponModule(DomCorePlugin domCorePlugin) {
        this.plugin = domCorePlugin;
    }

    public void enable() {
        this.config = new RandomWeaponConfig(this.plugin.getConfig(), this.plugin.getLogger());
        this.appraisalEconomy = new AppraisalEconomy();
        NamespacedKeys namespacedKeys = new NamespacedKeys(this.plugin);
        this.pdcManager = new PDCManager(namespacedKeys, this.plugin);
        QualityManager qualityManager = new QualityManager(this.config);
        StatManager statManager = new StatManager(this.config);
        EffectManager effectManager = new EffectManager(this.config);
        this.loreManager = new LoreManager(this.config);
        this.sandbagManager = new SandbagManager(this.pdcManager);
        this.appraisalManager = new AppraisalManager(qualityManager, statManager, effectManager);
        this.randomWeaponManager = new RandomWeaponManager(this.config, qualityManager, statManager, effectManager, this.loreManager, this.pdcManager);
        this.loreManager.setPdcManager(this.pdcManager);
        this.opAppraisalGui = new OpAppraisalGui(this.pdcManager, this.randomWeaponManager, this.plugin);
        this.registerListeners(effectManager, this.opAppraisalGui);
        this.registerCommands();
        this.warnMissingConfigKeys();
        this.plugin.getLogger().info("DomCore \u30b7\u30b9\u30c6\u30e0\u7d71\u5408\u7248\u304c\u6709\u52b9\u306b\u306a\u308a\u307e\u3057\u305f\u3002");
    }

    private void warnMissingConfigKeys() {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string : List.of("appraisal.require-economy", "special-effects.weights", "bulk-break", "weapon-shop")) {
            if (this.plugin.getConfig().contains(string)) continue;
            arrayList.add(string);
        }
        if (!arrayList.isEmpty()) {
            this.plugin.getLogger().warning("config.yml \u306b\u6b21\u306e\u30ad\u30fc\u304c\u3042\u308a\u307e\u305b\u3093: " + String.join((CharSequence)", ", arrayList) + " \u2014 plugins/DomCore/config.yml \u3078\u8ffd\u8a18\u3057\u3066\u304f\u3060\u3055\u3044\uff08\u65e2\u5b9a\u5024\u3067\u52d5\u4f5c\u3057\u307e\u3059\uff09");
        }
    }

    private void registerListeners(EffectManager effectManager, OpAppraisalGui opAppraisalGui) {
        PluginManager pluginManager = this.plugin.getServer().getPluginManager();
        pluginManager.registerEvents((Listener)new DamageListener(this.pdcManager, effectManager, this.config), (Plugin)this.plugin);
        pluginManager.registerEvents((Listener)new WeaponCreationListener(this.pdcManager, this.loreManager), (Plugin)this.plugin);
        pluginManager.registerEvents((Listener)new CraftingListener(this.pdcManager, (Plugin)this.plugin, this.loreManager), (Plugin)this.plugin);
        pluginManager.registerEvents((Listener)new AppraiserVillagerListener(this.pdcManager), (Plugin)this.plugin);
        pluginManager.registerEvents((Listener)new AppraisalGuiListener(this.pdcManager, this.appraisalEconomy, this.appraisalManager, this.randomWeaponManager, this.config, (Plugin)this.plugin, opAppraisalGui), (Plugin)this.plugin);
        pluginManager.registerEvents((Listener)new OpAppraisalListener(opAppraisalGui), (Plugin)this.plugin);
        pluginManager.registerEvents((Listener)new WeaponShopListener(this.pdcManager, this.appraisalEconomy, this.randomWeaponManager, this.config), (Plugin)this.plugin);
        pluginManager.registerEvents((Listener)new ArmorEffectListener(this.pdcManager, this.randomWeaponManager), (Plugin)this.plugin);
        pluginManager.registerEvents((Listener)new RangedEffectListener(this.pdcManager, this.loreManager, this.plugin), (Plugin)this.plugin);
        pluginManager.registerEvents((Listener)new SandbagListener(this.pdcManager, this.sandbagManager, this.plugin), (Plugin)this.plugin);
        pluginManager.registerEvents((Listener)new KillListener(this.pdcManager, this.loreManager), (Plugin)this.plugin);
        pluginManager.registerEvents((Listener)new ToolEffectListener(this.pdcManager, this.loreManager, this.appraisalEconomy, this.config, (Plugin)this.plugin), (Plugin)this.plugin);
    }

    private void registerCommands() {
        GiveWeaponSubCommand giveWeaponSubCommand = new GiveWeaponSubCommand(this.randomWeaponManager, this.sandbagManager);
        StatsSubCommand statsSubCommand = new StatsSubCommand(this.pdcManager);
        AppraisalAdminCommand appraisalAdminCommand = new AppraisalAdminCommand(this.sandbagManager, this.pdcManager);
        DomCoreCommand domCoreCommand = new DomCoreCommand(giveWeaponSubCommand, statsSubCommand, appraisalAdminCommand, () -> {
            this.plugin.reloadConfig();
            this.config.reload(this.plugin.getConfig());
        });
        PluginCommand pluginCommand = this.plugin.getCommand("domcore");
        if (pluginCommand != null) {
            pluginCommand.setExecutor((CommandExecutor)domCoreCommand);
            pluginCommand.setTabCompleter((TabCompleter)domCoreCommand);
        }
    }

    public void disable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            InventoryHolder inventoryHolder = player.getOpenInventory().getTopInventory().getHolder();
            // OP鑑定画面を閉じずに残すと、listener解除後にプレビュー用クローンを
            // 素の持ち出し操作で拾えてしまう(実体はreturnAllPendingで既に返却済みのため複製になる)。
            if (!(inventoryHolder instanceof AppraisalInventoryHolder)
                    && !(inventoryHolder instanceof WeaponShopInventoryHolder)
                    && !(inventoryHolder instanceof OpQualityStatsInventoryHolder)
                    && !(inventoryHolder instanceof OpEffectsInventoryHolder)) continue;
            player.closeInventory();
        }
        AppraisalProcessTask.returnAllPending();
        if (this.opAppraisalGui != null) {
            this.opAppraisalGui.returnAllPending();
        }
    }
}

