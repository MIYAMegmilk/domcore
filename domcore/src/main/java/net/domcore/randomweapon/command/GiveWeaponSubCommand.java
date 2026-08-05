/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 */
package net.domcore.randomweapon.command;

import java.util.Optional;
import net.domcore.randomweapon.manager.RandomWeaponManager;
import net.domcore.randomweapon.manager.SandbagManager;
import net.domcore.randomweapon.model.WeaponQuality;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class GiveWeaponSubCommand {
    private final RandomWeaponManager manager;
    private final SandbagManager sandbagManager;

    public GiveWeaponSubCommand(RandomWeaponManager randomWeaponManager, SandbagManager sandbagManager) {
        this.manager = randomWeaponManager;
        this.sandbagManager = sandbagManager;
    }

    public void execute(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length == 0) {
            commandSender.sendMessage("\u00a7c\u4f7f\u7528\u6cd5: /domcore give [\u30d7\u30ec\u30a4\u30e4\u30fc\u540d] <\u6b66\u5668\u306e\u540d\u524d|\u7d20\u6750\u540d> [\u54c1\u8cea]");
            commandSender.sendMessage("\u00a7e\u307e\u305f\u306f: /domcore give <\u6b66\u5668\u306e\u540d\u524d|\u7d20\u6750\u540d> [\u54c1\u8cea]");
        } else {
            Object object;
            String string;
            Player player;
            String string2 = null;
            Player player2 = Bukkit.getPlayer((String)stringArray[0]);
            if (player2 != null) {
                player = player2;
                if (stringArray.length < 2) {
                    commandSender.sendMessage("\u00a7c\u6b66\u5668\u306e\u540d\u524d\u307e\u305f\u306f\u7d20\u6750\u540d\u3092\u6307\u5b9a\u3057\u3066\u304f\u3060\u3055\u3044\u3002");
                    return;
                }
                string = stringArray[1];
                if (stringArray.length >= 3) {
                    string2 = stringArray[2];
                }
            } else {
                if (!(commandSender instanceof Player)) {
                    commandSender.sendMessage("\u00a7c\u30b3\u30f3\u30bd\u30fc\u30eb\u304b\u3089\u5b9f\u884c\u3059\u308b\u5834\u5408\u306f\u30d7\u30ec\u30a4\u30e4\u30fc\u540d\u3092\u6307\u5b9a\u3057\u3066\u304f\u3060\u3055\u3044\u3002");
                    return;
                }
                // 逆コンパイラが1つの変数スロットに Player と String を同居させていたので分離した。
                // 元は object へ Player を入れてから player に代入していたが、
                // 直後の 64 行目で object は String（小文字化した名前）として上書きされる。
                player = (Player)commandSender;
                string = stringArray[0];
                if (stringArray.length >= 2) {
                    string2 = stringArray[1];
                }
            }
            if (((String)(object = string.toLowerCase())).equals("yoguire")) {
                ItemStack itemStack = this.manager.createYoguire();
                player.getInventory().addItem(new ItemStack[]{itemStack});
                commandSender.sendMessage("\u00a7a" + player.getName() + " \u306b\u30e6\u30cb\u30fc\u30af\u6b66\u5668\u300c\u591c\u55b0\u300d\u3092\u4ed8\u4e0e\u3057\u307e\u3057\u305f\u3002");
            } else if (((String)object).equals("juha")) {
                ItemStack itemStack = this.manager.createHeavyGreataxe();
                player.getInventory().addItem(new ItemStack[]{itemStack});
                commandSender.sendMessage("\u00a7a" + player.getName() + " \u306b\u30e6\u30cb\u30fc\u30af\u6b66\u5668\u300c\u91cd\u7834\u306e\u5de8\u65a7\u300d\u3092\u4ed8\u4e0e\u3057\u307e\u3057\u305f\u3002");
            } else if (((String)object).equals("rapier")) {
                ItemStack itemStack = this.manager.createRapier();
                player.getInventory().addItem(new ItemStack[]{itemStack});
                commandSender.sendMessage("\u00a7a" + player.getName() + " \u306b\u30e6\u30cb\u30fc\u30af\u6b66\u5668\u300c\u30ec\u30a4\u30d4\u30a2\u300d\u3092\u4ed8\u4e0e\u3057\u307e\u3057\u305f\u3002");
            } else if (((String)object).equals("lance")) {
                ItemStack itemStack = this.manager.createLance();
                player.getInventory().addItem(new ItemStack[]{itemStack});
                commandSender.sendMessage("\u00a7a" + player.getName() + " \u306b\u30e6\u30cb\u30fc\u30af\u6b66\u5668\u300c\u30e9\u30f3\u30b9\u300d\u3092\u4ed8\u4e0e\u3057\u307e\u3057\u305f\u3002");
            } else if (((String)object).equals("hinoki")) {
                ItemStack itemStack = this.manager.createCypressStick();
                player.getInventory().addItem(new ItemStack[]{itemStack});
                commandSender.sendMessage("\u00a7a" + player.getName() + " \u306b\u30e6\u30cb\u30fc\u30af\u6b66\u5668\u300c\u30d2\u30ce\u30ad\u306e\u68d2\u300d\u3092\u4ed8\u4e0e\u3057\u307e\u3057\u305f\u3002");
            } else if (((String)object).equals("wooden_bat")) {
                ItemStack itemStack = this.manager.createWoodenBat();
                player.getInventory().addItem(new ItemStack[]{itemStack});
                commandSender.sendMessage("\u00a7a" + player.getName() + " \u306b\u30e6\u30cb\u30fc\u30af\u6b66\u5668\u300c\u6728\u88fd\u30d0\u30c3\u30c8\u300d\u3092\u4ed8\u4e0e\u3057\u307e\u3057\u305f\u3002");
            } else if (((String)object).equals("metal_bat")) {
                ItemStack itemStack = this.manager.createMetalBat();
                player.getInventory().addItem(new ItemStack[]{itemStack});
                commandSender.sendMessage("\u00a7a" + player.getName() + " \u306b\u30e6\u30cb\u30fc\u30af\u6b66\u5668\u300c\u91d1\u5c5e\u30d0\u30c3\u30c8\u300d\u3092\u4ed8\u4e0e\u3057\u307e\u3057\u305f\u3002");
            } else if (((String)object).equals("spear")) {
                ItemStack itemStack = this.manager.createSpear();
                player.getInventory().addItem(new ItemStack[]{itemStack});
                commandSender.sendMessage("\u00a7a" + player.getName() + " \u306b\u30e6\u30cb\u30fc\u30af\u6b66\u5668\u300c\u30b9\u30d4\u30a2\u300d\u3092\u4ed8\u4e86\u3057\u307e\u3057\u305f\u3002");
            } else if (((String)object).equals("sandbag")) {
                ItemStack itemStack = this.sandbagManager.createSandbagItem();
                player.getInventory().addItem(new ItemStack[]{itemStack});
                commandSender.sendMessage("\u00a7a" + player.getName() + " \u306b\u300c\u30b5\u30f3\u30c9\u30d0\u30c3\u30b0\u300d\u3092\u4ed8\u4e0e\u3057\u307e\u3057\u305f\u3002");
            } else {
                Material material = Material.matchMaterial((String)string.toUpperCase());
                if (material == null) {
                    commandSender.sendMessage("\u00a7c\u4e0d\u6b63\u306a\u7d20\u6750\u540d\u307e\u305f\u306f\u30e6\u30cb\u30fc\u30af\u6b66\u5668\u540d\u3067\u3059\u3002");
                } else {
                    Optional<WeaponQuality> optional = Optional.empty();
                    if (string2 != null) {
                        try {
                            optional = Optional.of(WeaponQuality.valueOf(string2.toUpperCase()));
                        }
                        catch (IllegalArgumentException illegalArgumentException) {
                            commandSender.sendMessage("\u00a7c\u4e0d\u6b63\u306a\u54c1\u8cea\u3067\u3059 (C, B, A, S, SS, SSS)");
                            return;
                        }
                    }
                    ItemStack itemStack = new ItemStack(material);
                    this.manager.generateWithQuality(itemStack, optional);
                    player.getInventory().addItem(new ItemStack[]{itemStack});
                    commandSender.sendMessage("\u00a7a" + player.getName() + " \u306b\u54c1\u8cea\u4ed8\u304d\u306e " + material.name() + " \u3092\u4ed8\u4e0e\u3057\u307e\u3057\u305f\u3002");
                }
            }
        }
    }
}

