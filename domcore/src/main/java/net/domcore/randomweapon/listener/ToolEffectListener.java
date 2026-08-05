/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.block.data.Ageable
 *  org.bukkit.block.data.BlockData
 *  org.bukkit.block.data.type.Farmland
 *  org.bukkit.block.data.type.Leaves
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerItemDamageEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitRunnable
 */
package net.domcore.randomweapon.listener;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.domcore.randomweapon.api.AppraisalEconomy;
import net.domcore.randomweapon.config.RandomWeaponConfig;
import net.domcore.randomweapon.manager.LoreManager;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.model.SpecialEffect;
import net.domcore.randomweapon.model.WeaponStats;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.block.data.type.Leaves;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public final class ToolEffectListener
implements Listener {
    private final PDCManager pdcManager;
    private final LoreManager loreManager;
    private final AppraisalEconomy economy;
    private final RandomWeaponConfig config;
    private final Plugin plugin;
    private boolean processing = false;

    public ToolEffectListener(PDCManager pDCManager, LoreManager loreManager, AppraisalEconomy appraisalEconomy, RandomWeaponConfig randomWeaponConfig, Plugin plugin) {
        this.pdcManager = pDCManager;
        this.loreManager = loreManager;
        this.economy = appraisalEconomy;
        this.config = randomWeaponConfig;
        this.plugin = plugin;
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onBlockBreakCount(BlockBreakEvent blockBreakEvent) {
        Optional<WeaponStats> optional;
        Player player;
        ItemStack itemStack;
        if (!(this.processing || (itemStack = (player = blockBreakEvent.getPlayer()).getInventory().getItemInMainHand()) == null || itemStack.getType().isAir() || (optional = this.pdcManager.readStats(itemStack)).isEmpty())) {
            boolean bl;
            WeaponStats weaponStats = optional.get();
            Material material = itemStack.getType();
            boolean bl2 = material.name().endsWith("_AXE");
            boolean bl3 = bl = material.name().endsWith("_PICKAXE") || material.name().endsWith("_SHOVEL");
            if (bl || bl2) {
                int n = this.pdcManager.getBrokenBlocks(itemStack) + 1;
                this.pdcManager.setBrokenBlocks(itemStack, n);
                int n2 = this.pdcManager.getPlayerKills(itemStack);
                int n3 = this.pdcManager.getMobKills(itemStack);
                int n4 = this.pdcManager.getTilledBlocks(itemStack);
                int n5 = this.pdcManager.getRangedHits(itemStack);
                this.loreManager.applyLore(itemStack, weaponStats, n2, n3, n, n4, n5);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onToolEffects(BlockBreakEvent blockBreakEvent) {
        Optional<WeaponStats> optional;
        Player player;
        ItemStack itemStack;
        if (!(this.processing || (itemStack = (player = blockBreakEvent.getPlayer()).getInventory().getItemInMainHand()) == null || itemStack.getType().isAir() || (optional = this.pdcManager.readStats(itemStack)).isEmpty())) {
            String string;
            WeaponStats weaponStats = optional.get();
            Block block = blockBreakEvent.getBlock();
            Set<SpecialEffect> set = weaponStats.specialEffects();
            if (set.contains((Object)SpecialEffect.ORE_DETECTOR)) {
                this.detectOres(player, block);
            }
            if (set.contains((Object)SpecialEffect.GOLD_RUSH) && ((string = block.getType().name()).contains("SAND") || string.contains("GRAVEL")) && Math.random() < 0.05) {
                int n = (int)(1.0 + Math.random() * 5.0);
                if (this.economy.isEnabled()) {
                    this.economy.deposit(player, n);
                    player.sendMessage("\u00a7e\u00a7l[!] \u7802\u91d1\u3092\u6398\u308a\u5f53\u3066\u307e\u3057\u305f\uff01 \u00a7a+" + n + "\u5186");
                }
            }
            if (set.contains((Object)SpecialEffect.FRUIT_HARVEST)) {
                this.applyFruitHarvest(block);
            }
            try {
                this.processing = true;
                if (set.contains((Object)SpecialEffect.EXPLOSIVE_MINING) && Math.random() < 0.15) {
                    this.break3x3(player, block, itemStack, true);
                }
                if (set.contains((Object)SpecialEffect.AREA_DIGGING)) {
                    this.break3x3(player, block, itemStack, false);
                }
                if (set.contains((Object)SpecialEffect.VEIN_MINER) && block.getType().name().contains("_ORE")) {
                    this.chainMine(player, block, block.getType(), itemStack, 0, new HashSet<Block>());
                }
                if (set.contains((Object)SpecialEffect.TREE_CAPITATOR) && ((string = block.getType().name()).contains("LOG") || string.contains("WOOD") || string.contains("STEM") || string.contains("HYPHAE")) && this.isNaturalTree(block)) {
                    this.chainCut(player, block, itemStack, 0, new HashSet<Block>());
                }
            }
            finally {
                this.processing = false;
            }
        }
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onCropHarvest(BlockBreakEvent blockBreakEvent) {
        Block block;
        Player player;
        ItemStack itemStack;
        if (!this.processing && (itemStack = (player = blockBreakEvent.getPlayer()).getInventory().getItemInMainHand()) != null && itemStack.getType().name().endsWith("_HOE") && this.isFullyGrownCrop(block = blockBreakEvent.getBlock())) {
            this.pdcManager.readStats(itemStack).ifPresent(weaponStats -> {
                Set<SpecialEffect> set = weaponStats.specialEffects();
                if (set.contains((Object)SpecialEffect.HARVEST_BLESSING) && Math.random() < 0.05) {
                    int n = (int)(1.0 + Math.random() * 5.0);
                    if (this.economy.isEnabled()) {
                        this.economy.deposit(player, n);
                        player.sendMessage("\u00a7e\u00a7l[!] \u8c4a\u7a63\u306e\u795d\u798f\u3092\u53d7\u3051\u307e\u3057\u305f\uff01 \u00a7a+" + n + "\u5186");
                    }
                }
                try {
                    this.processing = true;
                    this.applyCropBonuses(block, set);
                    if (set.contains((Object)SpecialEffect.AREA_HARVEST)) {
                        this.harvest3x3(player, block, itemStack, set);
                    }
                }
                finally {
                    this.processing = false;
                }
            });
        }
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onHoeInteract(PlayerInteractEvent playerInteractEvent) {
        Material material;
        Block block;
        Player player;
        ItemStack itemStack;
        if (playerInteractEvent.getAction() == Action.RIGHT_CLICK_BLOCK && (itemStack = (player = playerInteractEvent.getPlayer()).getInventory().getItemInMainHand()) != null && itemStack.getType().name().endsWith("_HOE") && (block = playerInteractEvent.getClickedBlock()) != null && ((material = block.getType()) == Material.DIRT || material == Material.GRASS_BLOCK || material == Material.COARSE_DIRT || material == Material.ROOTED_DIRT)) {
            this.pdcManager.readStats(itemStack).ifPresent(weaponStats -> {
                int n = this.pdcManager.getTilledBlocks(itemStack) + 1;
                this.pdcManager.setTilledBlocks(itemStack, n);
                int n2 = this.pdcManager.getPlayerKills(itemStack);
                int n3 = this.pdcManager.getMobKills(itemStack);
                int n4 = this.pdcManager.getBrokenBlocks(itemStack);
                int n5 = this.pdcManager.getRangedHits(itemStack);
                this.loreManager.applyLore(itemStack, (WeaponStats)weaponStats, n2, n3, n4, n, n5);
                if (weaponStats.specialEffects().contains((Object)SpecialEffect.WET_SOIL)) {
                    // BukkitRunnable は引数なしのコンストラクタしか無い。
                    // 逆コンパイラが外側インスタンス this を引数として書き出していたので外した。
                    new BukkitRunnable(){

                        public void run() {
                            Block block2 = block.getRelative(BlockFace.SELF);
                            if (block2.getType() == Material.FARMLAND) {
                                Farmland farmland = (Farmland)block2.getBlockData();
                                farmland.setMoisture(7);
                                block2.setBlockData((BlockData)farmland);
                            }
                        }
                    }.runTaskLater(this.plugin, 1L);
                }
            });
        }
    }

    @EventHandler
    public void onItemDamage(PlayerItemDamageEvent playerItemDamageEvent) {
        ItemStack itemStack = playerItemDamageEvent.getItem();
        this.pdcManager.readStats(itemStack).ifPresent(weaponStats -> {
            if (weaponStats.specialEffects().contains((Object)SpecialEffect.SAVING) && Math.random() < 0.5) {
                playerItemDamageEvent.setCancelled(true);
            }
        });
    }

    private boolean isFullyGrownCrop(Block block) {
        Ageable ageable;
        Ageable ageable2;
        BlockData blockData = block.getBlockData();
        boolean bl = blockData instanceof Ageable ? (ageable2 = (Ageable)blockData).getAge() == ageable2.getMaximumAge() : block.getType() == Material.NETHER_WART && (blockData = block.getBlockData()) instanceof Ageable && (ageable = (Ageable)blockData).getAge() == ageable.getMaximumAge();
        return bl;
    }

    private void applyCropBonuses(Block block, Set<SpecialEffect> set) {
        this.applyCropBonuses(block, block.getType(), set);
    }

    private void applyCropBonuses(Block block, Material material, Set<SpecialEffect> set) {
        Material material2;
        if (set.contains((Object)SpecialEffect.ABUNDANT_HARVEST) && (material2 = this.getCropDrop(material)) != null) {
            block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(material2, (int)(1.0 + Math.random() * 2.0)));
        }
        if (set.contains((Object)SpecialEffect.SEED_BACK) && (material2 = this.getCropSeed(material)) != null) {
            block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(material2, 1));
        }
    }

    private Material getCropDrop(Material material) {
        return switch (material) {
            case Material.WHEAT -> Material.WHEAT;
            case Material.CARROTS -> Material.CARROT;
            case Material.POTATOES -> Material.POTATO;
            case Material.BEETROOTS -> Material.BEETROOT;
            case Material.NETHER_WART -> Material.NETHER_WART;
            default -> null;
        };
    }

    private Material getCropSeed(Material material) {
        return switch (material) {
            case Material.WHEAT -> Material.WHEAT_SEEDS;
            default -> null;
            case Material.BEETROOTS -> Material.BEETROOT_SEEDS;
            case Material.MELON_STEM -> Material.MELON_SEEDS;
            case Material.PUMPKIN_STEM -> Material.PUMPKIN_SEEDS;
        };
    }

    private void harvest3x3(Player player, Block block, ItemStack itemStack, Set<SpecialEffect> set) {
        for (int i = -1; i <= 1; ++i) {
            for (int j = -1; j <= 1; ++j) {
                if (i == 0 && j == 0) continue;
                Block block2 = block.getRelative(i, 0, j);
                Material material = block2.getType();
                if (!this.isFullyGrownCrop(block2) || !this.breakBlock(player, block2, itemStack)) continue;
                this.applyCropBonuses(block2, material, set);
            }
        }
    }

    private void detectOres(Player player, Block block) {
        boolean bl = false;
        for (int i = -1; i <= 1; ++i) {
            block1: for (int j = -1; j <= 1; ++j) {
                for (int k = -1; k <= 1; ++k) {
                    Block block2 = block.getRelative(i, j, k);
                    if (!block2.getType().name().contains("_ORE")) continue;
                    bl = true;
                    continue block1;
                }
            }
        }
        if (bl) {
            player.sendActionBar((Component)Component.text((String)"\u00a76\u00a7l[!] \u5468\u56f2\u306b\u9271\u77f3\u306e\u6c17\u914d\u3092\u611f\u77e5\u3057\u307e\u3057\u305f\uff01"));
        }
    }

    private void break3x3(Player player, Block block, ItemStack itemStack, boolean bl) {
        BlockFace blockFace = this.getPlayerBlockFace(player);
        int n = block.getX();
        int n2 = block.getY();
        int n3 = block.getZ();
        for (int i = -1; i <= 1; ++i) {
            for (int j = -1; j <= 1; ++j) {
                for (int k = -1; k <= 1; ++k) {
                    Block block2;
                    Material material;
                    if (!(blockFace != BlockFace.UP && blockFace != BlockFace.DOWN ? (blockFace != BlockFace.NORTH && blockFace != BlockFace.SOUTH ? (blockFace != BlockFace.EAST && blockFace != BlockFace.WEST ? j == 0 : i == 0) : k == 0) : j == 0) || i == 0 && j == 0 && k == 0 || (material = (block2 = block.getWorld().getBlockAt(n + i, n2 + j, n3 + k)).getType()).isAir() || material == Material.BEDROCK) continue;
                    if (bl) {
                        if (!material.name().contains("STONE") && !material.name().contains("DEEPSLATE") && !material.name().contains("ORE") && !material.name().contains("OBSIDIAN")) continue;
                        this.breakBlock(player, block2, itemStack);
                        continue;
                    }
                    String string = material.name();
                    if (!string.contains("DIRT") && !string.contains("GRASS") && !string.contains("SAND") && !string.contains("GRAVEL") && !string.contains("CLAY")) continue;
                    this.breakBlock(player, block2, itemStack);
                }
            }
        }
    }

    private BlockFace getPlayerBlockFace(Player player) {
        float f = player.getLocation().getPitch();
        if (f > 45.0f) {
            return BlockFace.UP;
        }
        if (f < -45.0f) {
            return BlockFace.DOWN;
        }
        float f2 = player.getLocation().getYaw();
        if (f2 < 0.0f) {
            f2 += 360.0f;
        }
        if (f2 >= 315.0f || f2 < 45.0f) {
            return BlockFace.SOUTH;
        }
        if (f2 >= 45.0f && f2 < 135.0f) {
            return BlockFace.WEST;
        }
        return f2 >= 135.0f && f2 < 225.0f ? BlockFace.NORTH : BlockFace.EAST;
    }

    private void chainMine(Player player, Block block, Material material, ItemStack itemStack, int n, Set<Block> set) {
        if (n <= 20 && set.size() < this.config.getVeinMinerMaxBlocks() && !set.contains(block)) {
            set.add(block);
            for (BlockFace blockFace : BlockFace.values()) {
                if (!blockFace.isCartesian()) continue;
                if (set.size() >= this.config.getVeinMinerMaxBlocks()) {
                    return;
                }
                Block block2 = block.getRelative(blockFace);
                if (set.contains(block2) || block2.getType() != material || !this.breakBlock(player, block2, itemStack)) continue;
                this.chainMine(player, block2, material, itemStack, n + 1, set);
            }
        }
    }

    private boolean isNaturalTree(Block block) {
        for (int i = -3; i <= 3; ++i) {
            for (int j = -3; j <= 3; ++j) {
                for (int k = -3; k <= 3; ++k) {
                    Leaves leaves;
                    BlockData blockData;
                    Block block2 = block.getRelative(i, j, k);
                    if (!block2.getType().name().contains("LEAVES") || !((blockData = block2.getBlockData()) instanceof Leaves) || (leaves = (Leaves)blockData).isPersistent()) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private void chainCut(Player player, Block block, ItemStack itemStack, int n, Set<Block> set) {
        if (n <= 64 && set.size() < this.config.getTreeCapitatorMaxBlocks() && !set.contains(block)) {
            set.add(block);
            for (int i = -1; i <= 1; ++i) {
                for (int j = -1; j <= 1; ++j) {
                    for (int k = -1; k <= 1; ++k) {
                        if (set.size() >= this.config.getTreeCapitatorMaxBlocks()) {
                            return;
                        }
                        Block block2 = block.getRelative(i, j, k);
                        String string = block2.getType().name();
                        if (set.contains(block2) || i == 0 && j == 0 && k == 0 || !string.contains("LOG") && !string.contains("WOOD") && !string.contains("STEM") && !string.contains("HYPHAE") || !this.breakBlock(player, block2, itemStack)) continue;
                        this.chainCut(player, block2, itemStack, n + 1, set);
                    }
                }
            }
        }
    }

    private boolean breakBlock(Player player, Block block, ItemStack itemStack) {
        if (block.getType().isAir() || block.getType() == Material.BEDROCK) {
            return false;
        }
        BlockBreakEvent blockBreakEvent = new BlockBreakEvent(block, player);
        Bukkit.getPluginManager().callEvent((Event)blockBreakEvent);
        if (blockBreakEvent.isCancelled()) {
            return false;
        }
        if (!blockBreakEvent.isDropItems()) {
            block.setType(Material.AIR);
            return true;
        }
        block.breakNaturally(itemStack, true, true);
        return true;
    }

    private void applyFruitHarvest(Block block) {
        String string = block.getType().name();
        if (string.contains("LOG") || string.contains("LEAVES")) {
            double d = Math.random();
            if (d < 0.1) {
                block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(Material.APPLE));
            } else if (d < 0.25) {
                block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(Material.STICK, 2));
            }
        }
    }
}

