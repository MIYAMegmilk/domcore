package net.domcore.randomweapon.op;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.domcore.randomweapon.manager.PDCManager;
import net.domcore.randomweapon.manager.RandomWeaponManager;
import net.domcore.randomweapon.model.SpecialEffect;
import net.domcore.randomweapon.model.WeaponQuality;
import net.domcore.randomweapon.model.WeaponStats;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

// OP鑑定GUI（品質・個体値・特殊効果を自由指定して即時確定する経路）の画面構築とセッション管理を一手に引き受ける。
public final class OpAppraisalGui {
    public static final int SIZE = 54;
    private static final int[] QUALITY_SLOTS = new int[]{10, 11, 12, 13, 14, 15};
    private static final Material[] QUALITY_MATERIALS = new Material[]{
            Material.WHITE_DYE, Material.LIME_DYE, Material.LIGHT_BLUE_DYE,
            Material.PURPLE_DYE, Material.YELLOW_DYE, Material.NETHER_STAR,
    };
    public static final int SLOT_ATTACK_DAMAGE = 20;
    public static final int SLOT_DURABILITY = 22;
    public static final int SLOT_ATTACK_SPEED = 24;
    private static final int SLOT_WEAPON_PREVIEW = 31;
    public static final int SLOT_STATS_CANCEL = 45;
    public static final int SLOT_STATS_NEXT = 49;
    private static final int EFFECTS_PER_PAGE = 45;
    public static final int SLOT_EFFECTS_PREV_PAGE = 45;
    public static final int SLOT_EFFECTS_BACK = 46;
    public static final int SLOT_EFFECTS_CONFIRM = 49;
    public static final int SLOT_EFFECTS_CANCEL = 50;
    public static final int SLOT_EFFECTS_NEXT_PAGE = 53;

    // 現状の処理では未使用だが、他GUIとのコンストラクタ形を揃えるため保持する（仕様指定）。
    private final PDCManager pdcManager;
    private final RandomWeaponManager weaponManager;
    private final Plugin plugin;
    private final Map<UUID, OpAppraisalSession> sessions = new ConcurrentHashMap<>();
    // 画面A/B間の直接遷移は同tick内でclose→openが走るため、その際のonInventoryCloseで
    // 誤ってcancelSessionが呼ばれ武器が返却されてしまうのを防ぐためのガード。
    private final Set<UUID> switchingScreens = ConcurrentHashMap.newKeySet();

    public OpAppraisalGui(PDCManager pdcManager, RandomWeaponManager weaponManager, Plugin plugin) {
        this.pdcManager = pdcManager;
        this.weaponManager = weaponManager;
        this.plugin = plugin;
    }

    public Map<UUID, OpAppraisalSession> sessions() {
        return this.sessions;
    }

    public boolean isSwitchingScreens(UUID uuid) {
        return this.switchingScreens.contains(uuid);
    }

    // プラグイン無効化(/reload等)時にOP鑑定セッション中だったアイテムを失わないための救済。
    // AppraisalProcessTask.returnAllPending() と同じ役割。
    public void returnAllPending() {
        for (Map.Entry<UUID, OpAppraisalSession> entry : this.sessions.entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player != null) {
                this.returnItem(player, entry.getValue().weapon());
            }
        }
        this.sessions.clear();
    }

    // スロット番号→品質の対応表をここに一元化し、GUI構築側とクリック判定側で重複させない。
    public static WeaponQuality qualityForSlot(int slot) {
        WeaponQuality[] qualities = WeaponQuality.values();
        for (int i = 0; i < QUALITY_SLOTS.length && i < qualities.length; ++i) {
            if (QUALITY_SLOTS[i] == slot) {
                return qualities[i];
            }
        }
        return null;
    }

    public void startSession(Player player, ItemStack weapon) {
        UUID uuid = player.getUniqueId();
        // 通常はGUIを閉じた時点で前のセッションはcancelSessionされて消えているはずだが、
        // 想定外の経路で二重開始された場合に前セッションの武器を握りつぶさないための保険。
        // 新セッションをmapへ入れる前にcloseInventory()を済ませることで、
        // このclose処理が(前セッションではなく)新セッションを誤ってcancelSessionしてしまうのを防ぐ。
        this.switchingScreens.add(uuid);
        try {
            OpAppraisalSession previous = this.sessions.remove(uuid);
            if (previous != null) {
                this.returnItem(player, previous.weapon());
            }
            player.closeInventory();
        } finally {
            this.switchingScreens.remove(uuid);
        }
        OpAppraisalSession session = new OpAppraisalSession(weapon);
        this.sessions.put(uuid, session);
        // 同tickでのclose→openはクライアント側のGUI描画と競合するため次tickにずらす。
        Bukkit.getScheduler().runTask(this.plugin, () -> this.openStatsScreen(player, session));
    }

    public void openStatsScreen(Player player, OpAppraisalSession session) {
        OpQualityStatsInventoryHolder holder = new OpQualityStatsInventoryHolder(session);
        Inventory inventory = Bukkit.createInventory((InventoryHolder) holder, SIZE, Component.text("OP鑑定 - ステータス設定"));
        holder.setInventory(inventory);
        this.fillStatsScreen(inventory, session);
        this.openWithoutFalseCancel(player, inventory);
    }

    public void refreshStatsScreen(Inventory inventory, OpAppraisalSession session) {
        this.fillStatsScreen(inventory, session);
    }

    private void fillStatsScreen(Inventory inventory, OpAppraisalSession session) {
        ItemStack filler = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of(), false);
        for (int i = 0; i < SIZE; ++i) {
            inventory.setItem(i, filler);
        }
        WeaponQuality[] qualities = WeaponQuality.values();
        for (int i = 0; i < QUALITY_SLOTS.length && i < qualities.length; ++i) {
            WeaponQuality quality = qualities[i];
            boolean selected = session.quality() == quality;
            inventory.setItem(QUALITY_SLOTS[i], this.createItem(QUALITY_MATERIALS[i], "§f品質: " + quality.getDisplayName(), List.of(), selected));
        }
        inventory.setItem(SLOT_ATTACK_DAMAGE, this.createItem(Material.IRON_SWORD, "§e追加攻撃力: +" + session.bonusAttackDamage(),
                List.of("§7左クリック: +1 (Shift: +10)", "§7右クリック: -1 (Shift: -10)"), false));
        inventory.setItem(SLOT_DURABILITY, this.createItem(Material.ANVIL, "§a追加耐久値: +" + session.bonusDurability(),
                List.of("§7左クリック: +10 (Shift: +100)", "§7右クリック: -10 (Shift: -100)"), false));
        inventory.setItem(SLOT_ATTACK_SPEED, this.createItem(Material.FEATHER, String.format("§b追加攻撃速度: +%.2f", session.bonusAttackSpeed()),
                List.of("§7左クリック: +0.05 (Shift: +0.5)", "§7右クリック: -0.05 (Shift: -0.5)"), false));
        inventory.setItem(SLOT_WEAPON_PREVIEW, session.weapon().clone());
        inventory.setItem(SLOT_STATS_CANCEL, this.createItem(Material.RED_STAINED_GLASS_PANE, "§c§lキャンセル", List.of("§7鑑定をやめてアイテムを返却します。"), false));
        inventory.setItem(SLOT_STATS_NEXT, this.createItem(Material.LIME_STAINED_GLASS_PANE, "§a§l次へ（特殊効果選択）", List.of(), false));
    }

    public void openEffectsScreen(Player player, OpAppraisalSession session) {
        OpEffectsInventoryHolder holder = new OpEffectsInventoryHolder(session);
        Inventory inventory = Bukkit.createInventory((InventoryHolder) holder, SIZE, Component.text("OP鑑定 - 特殊効果選択"));
        holder.setInventory(inventory);
        this.fillEffectsScreen(inventory, session);
        this.openWithoutFalseCancel(player, inventory);
    }

    public void refreshEffectsScreen(Inventory inventory, OpAppraisalSession session) {
        this.fillEffectsScreen(inventory, session);
    }

    private void fillEffectsScreen(Inventory inventory, OpAppraisalSession session) {
        ItemStack filler = this.createItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of(), false);
        for (int i = 0; i < SIZE; ++i) {
            inventory.setItem(i, filler);
        }
        SpecialEffect[] effects = SpecialEffect.values();
        int start = session.effectPage() * EFFECTS_PER_PAGE;
        for (int i = 0; i < EFFECTS_PER_PAGE; ++i) {
            int index = start + i;
            if (index >= effects.length) {
                inventory.setItem(i, filler);
                continue;
            }
            SpecialEffect effect = effects[index];
            boolean selected = session.containsEffect(effect);
            String name = selected ? "§a✔ " + effect.getDisplayName() : "§7" + effect.getDisplayName();
            inventory.setItem(i, this.createItem(Material.PRISMARINE_SHARD, name, List.of("§7" + effect.getDescription()), selected));
        }
        if (session.effectPage() > 0) {
            inventory.setItem(SLOT_EFFECTS_PREV_PAGE, this.createItem(Material.ARROW, "§e← 前ページ", List.of(), false));
        } else {
            inventory.setItem(SLOT_EFFECTS_PREV_PAGE, filler);
        }
        inventory.setItem(SLOT_EFFECTS_BACK, this.createItem(Material.ARROW, "§c戻る", List.of(), false));
        inventory.setItem(SLOT_EFFECTS_CONFIRM, this.createItem(Material.EMERALD_BLOCK, "§a§l確定（この内容で鑑定）", List.of(), false));
        inventory.setItem(SLOT_EFFECTS_CANCEL, this.createItem(Material.RED_STAINED_GLASS_PANE, "§c§lキャンセル", List.of(), false));
        int lastPage = (effects.length - 1) / EFFECTS_PER_PAGE;
        if (session.effectPage() < lastPage) {
            inventory.setItem(SLOT_EFFECTS_NEXT_PAGE, this.createItem(Material.ARROW, "§e次ページ →", List.of(), false));
        } else {
            inventory.setItem(SLOT_EFFECTS_NEXT_PAGE, filler);
        }
    }

    public void finalizeAndApply(Player player, OpAppraisalSession session) {
        WeaponStats stats = new WeaponStats(UUID.randomUUID(), session.quality(), session.bonusAttackDamage(), session.bonusDurability(), session.bonusAttackSpeed(), session.effects());
        this.weaponManager.applyFinalStats(session.weapon(), stats);
        this.sessions.remove(player.getUniqueId());
        player.closeInventory();
        this.returnItem(player, session.weapon());
        player.sendMessage("§a§l[OP鑑定] §f" + session.quality().getDisplayName() + " §fの鑑定を適用しました。");
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.5f);
    }

    public void cancelSession(Player player) {
        OpAppraisalSession session = this.sessions.get(player.getUniqueId());
        if (session == null) {
            return;
        }
        this.returnItem(player, session.weapon());
        // onInventoryCloseでの二重返却を防ぐため、closeInventory()の前に必ず外す。
        this.sessions.remove(player.getUniqueId());
        player.closeInventory();
    }

    private void returnItem(Player player, ItemStack item) {
        for (ItemStack leftover : player.getInventory().addItem(item).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }
    }

    private void openWithoutFalseCancel(Player player, Inventory inventory) {
        UUID uuid = player.getUniqueId();
        this.switchingScreens.add(uuid);
        try {
            player.openInventory(inventory);
        } finally {
            this.switchingScreens.remove(uuid);
        }
    }

    private ItemStack createItem(Material material, String name, List<String> lore, boolean glow) {
        ItemStack itemStack = new ItemStack(material);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setDisplayName(name);
            itemMeta.setLore(lore);
            if (glow) {
                // 選択中であることを示すためだけのグロー付与。効果自体に意味はないので隠す。
                itemMeta.addEnchant(Enchantment.UNBREAKING, 1, true);
                itemMeta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            }
            itemStack.setItemMeta(itemMeta);
        }
        return itemStack;
    }
}
