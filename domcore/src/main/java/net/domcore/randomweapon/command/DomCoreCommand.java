/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.Player
 *  org.jetbrains.annotations.NotNull
 */
package net.domcore.randomweapon.command;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.domcore.randomweapon.command.AppraisalAdminCommand;
import net.domcore.randomweapon.command.GiveWeaponSubCommand;
import net.domcore.randomweapon.command.StatsSubCommand;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class DomCoreCommand
implements CommandExecutor,
TabCompleter {
    private final GiveWeaponSubCommand giveCommand;
    private final StatsSubCommand statsCommand;
    private final AppraisalAdminCommand adminCommand;
    private final Runnable reloadAction;

    public DomCoreCommand(GiveWeaponSubCommand giveWeaponSubCommand, StatsSubCommand statsSubCommand, AppraisalAdminCommand appraisalAdminCommand, Runnable runnable) {
        this.giveCommand = giveWeaponSubCommand;
        this.statsCommand = statsSubCommand;
        this.adminCommand = appraisalAdminCommand;
        this.reloadAction = runnable;
    }

    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String string, String[] stringArray) {
        if (stringArray.length == 0) {
            commandSender.sendMessage("\u00a7e\u4f7f\u7528\u6cd5: /domcore <give|stats|spawn|spawnshop|removeshop|removeappraiser|getsandbag|reload>");
            return true;
        }
        String string2 = stringArray[0].toLowerCase();
        String[] stringArray2 = Arrays.copyOfRange(stringArray, 1, stringArray.length);
        switch (string2) {
            case "give": {
                this.giveCommand.execute(commandSender, stringArray2);
                break;
            }
            case "stats": {
                if (commandSender instanceof Player) {
                    Player player = (Player)commandSender;
                    this.statsCommand.execute(player);
                    break;
                }
                commandSender.sendMessage("\u00a7c\u30d7\u30ec\u30a4\u30e4\u30fc\u306e\u307f\u5b9f\u884c\u53ef\u80fd\u3067\u3059\u3002");
                break;
            }
            case "spawn": 
            case "spawnshop": 
            case "removeshop": 
            case "removeappraiser": 
            case "getsandbag": {
                this.adminCommand.onCommand(commandSender, command, string, new String[]{string2});
                break;
            }
            case "reload": {
                this.reloadAction.run();
                commandSender.sendMessage("\u00a7a\u8a2d\u5b9a\u3092\u518d\u8aad\u307f\u8fbc\u307f\u3057\u307e\u3057\u305f\u3002");
                break;
            }
            default: {
                commandSender.sendMessage("\u00a7c\u4e0d\u660e\u306a\u30b5\u30d6\u30b3\u30de\u30f3\u30c9\u3067\u3059\u3002");
            }
        }
        return true;
    }

    public List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String string, String[] stringArray) {
        Player player;
        if (stringArray.length == 1) {
            return List.of("give", "stats", "spawn", "spawnshop", "removeshop", "removeappraiser", "getsandbag", "reload");
        }
        if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("give")) {
            ArrayList<String> arrayList = new ArrayList<String>();
            arrayList.add("yoguire");
            arrayList.add("juha");
            arrayList.add("rapier");
            arrayList.add("lance");
            arrayList.add("hinoki");
            arrayList.add("wooden_bat");
            arrayList.add("metal_bat");
            arrayList.add("spear");
            arrayList.add("sandbag");
            for (Player player2 : Bukkit.getOnlinePlayers()) {
                arrayList.add(player2.getName());
            }
            return arrayList;
        }
        if (stringArray.length == 3 && stringArray[0].equalsIgnoreCase("give") && (player = Bukkit.getPlayer((String)stringArray[1])) != null) {
            return List.of("yoguire", "juha", "rapier", "lance", "hinoki", "wooden_bat", "metal_bat", "spear", "sandbag");
        }
        return new ArrayList<String>();
    }
}

