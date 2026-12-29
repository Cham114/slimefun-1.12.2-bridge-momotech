package port.momotech;

import io.github.thebusybiscuit.slimefun4.api.SlimefunAddon;
import org.bukkit.event.Event;
import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.handlers.ItemUseHandler;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import static port.momotech.Machine.*;

public final class MomoTech extends JavaPlugin implements SlimefunAddon, Listener {
    static final RecipeType TABLE = RecipeType.ENHANCED_CRAFTING_TABLE;
    static final RecipeType ALTAR = RecipeType.ANCIENT_ALTAR;
    static final RecipeType INFO = RecipeType.NULL;
    static final int[] NO_SLOTS = {};
    static final int[] OUTPUTS = slots(0, 8);
    private ItemGroup materials, minerals, cobble, machines;
    private SlimefunItem shellItem;
    ItemStack shell, none, alpha, beta, unstable;
    int registered;

    @Override public JavaPlugin getJavaPlugin() { return this; }
    @Override public String getBugTrackerURL() { return null; }

    @Override public void onEnable() {
        materials = group("items", Material.NETHER_STAR, "材料与工具");
        minerals = group("minerals", Material.DIAMOND, "压缩矿物");
        cobble = group("cobble", Material.COBBLESTONE, "压缩圆石");
        machines = group("machines", Material.PISTON_BASE, "基础机器");
        shellItem = component(materials, stack("EMPTY_SHELL", Material.STRUCTURE_VOID, "&7空",
            "&7手持木镐破坏方块时随机掉落", "&f&lNULL"), INFO, middle(Material.WOOD_PICKAXE));
        shell = shellItem.getItem();
        ItemStack stone = new ItemStack(Material.COBBLESTONE);
        ItemStack current = stone, third = null;
        for (int i = 0; i < 50; i++) {
            current = component(cobble, stack("COBBLESTONE" + i, Material.COBBLESTONE,
                "&c> &f" + (i + 1) + "重压缩圆石", "&7不用怀疑, 材料而已"), TABLE,
                ring(current, i == 0 ? shell : current)).getItem();
            if (i == 2) third = current;
        }
        none = component(materials, stack("NONE", data(Material.WOOL, 15), "&eNONE", "&7一片虚无"),
            ALTAR, ring(shell, third)).getItem();
        ItemStack glass = new ItemStack(Material.GLASS);
        ItemStack dirt = new ItemStack(Material.DIRT);
        machine("NONE_GENERATOR", dirt, "&aNONE 制造器", "九格物品种类和堆叠数均须互不相同",
            TABLE, grid(dirt,dirt,dirt, glass,none,glass, shell,shell,shell),
            18, slots(0,9), new int[]{13}, m -> puzzle(m, none, null, null));
        ItemStack maker = machine("CREATIVE_ITEM_GENERATOR", stone, "&e原始物质制造器", "三行各自严格递减出α，严格递增出β",
            TABLE, grid(stone,stone,stone, glass,none,glass, shell,shell,shell),
            36, slots(0,27), new int[]{31}, m -> puzzle(m, null, alpha, beta));
        alpha = item("CREATIVE", Material.END_CRYSTAL, "&c原始物质α", "三行均按 9 → 1 排列数量", INFO, middle(maker));
        beta = item("CREATIVE_I", Material.END_CRYSTAL, "&6原始物质β", "三行均按 1 → 9 排列数量", INFO, middle(maker));
        unstable = component(materials, stack("UNCONTROLLABLE_EMPTY_", data(Material.STAINED_GLASS_PANE,7),
            "&8&l&k123&f&l不可控空"), TABLE, grid(shell,none,shell, none,none,none, alpha,none,beta)).getItem();
        int[] out = slots(2,9);
        ItemStack base = machine("EMPTY_SHELL_GENERATOR", data(Material.CONCRETE,15), "&d空生成器", "左侧放任意物品，每个换 8 个空",
            TABLE, grid(none,unstable,none, none,unstable,none, none,none,none),
            9, new int[]{0}, out, m -> {
                if (!empty(m.getItemInSlot(0)) && put(m, out, shell, 8)) consume(m, 0);
            });
        machine("COBBLESTONE_STORE", glass, "&b石质储存", "提供54格的储存空间", TABLE,
            grid(stone,shell,stone, shell,null,shell, stone,shell,stone), 54, slots(0,54), slots(0,54), null);
        getServer().getPluginManager().registerEvents(this, this);
        registerMinerals();
        new Generators(this).register();
        new Quantum(this).register(base);
        new Magnetizer(this, materials);
        saveDefaultConfig();
        new Advanced(this).register();
        getLogger().info("MomoTech 1.12.2: " + registered + " entries registered");
    }

    private void registerMinerals() {
        String[] ids = {"DIAMOND", "NETHERITE", "COAL", "EMERALD", "QUARTZ", "REDSTONE", "IRON", "GOLD", "LAPIS"};
        String[] names = {"钻石", "下界合金", "煤炭", "绿宝石", "石英", "红石", "铁", "金", "青金石"};
        String[] tiers = {"I", "II", "III"};
        ItemStack[] bases = grid(Material.DIAMOND, Material.NETHER_STAR, Material.COAL, Material.EMERALD,
            Material.QUARTZ, Material.REDSTONE, Material.IRON_INGOT, Material.GOLD_INGOT, data(Material.INK_SACK,4));
        ItemStack[] max = new ItemStack[9];
        for (int i = 0; i < ids.length; i++) {
            ItemStack base = bases[i];
            for (int j = 0; j < tiers.length; j++) {
                SlimefunItemStack product = stack("MINERAL_" + ids[i] + "_BLOCK_" + tiers[j], bases[i],
                    "&f" + "壹贰叁".charAt(j) + "重压缩" + names[i], "&7挤压矿物产生的精华...");
                base = component(minerals, product, TABLE, ring(base, j == 0 ? shell : base)).getItem();
            }
            max[i] = base;
        }
        item("CH", Material.PAPER, "&e&lChenmose", "提供了一些主意，是本附属创始人之一", RecipeType.MAGIC_WORKBENCH, max);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void mine(BlockBreakEvent event) {
        if (event.getPlayer().getGameMode() != GameMode.SURVIVAL || shellItem.isDisabled()
            || event.getPlayer().getInventory().getItemInMainHand().getType() != Material.WOOD_PICKAXE
            || ThreadLocalRandom.current().nextInt(101) > 8 || !shellItem.canUse(event.getPlayer(), false)) return;
        event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), shell.clone());
    }

    ItemGroup group(String key, Material icon, String title) {
        ItemStack display = new ItemStack(icon);
        ItemMeta meta = display.getItemMeta();
        meta.setDisplayName("§d陌陌科技 §8· §f" + title);
        display.setItemMeta(meta);
        return new ItemGroup(new NamespacedKey(this, key), display);
    }

    static ItemStack data(Material type, int value) { return new ItemStack(type, 1, (short) value); }
    static ItemStack[] middle(Object center) { return ring(null, center); }
    static ItemStack[] ring(Object edge, Object center) {
        return grid(edge,edge,edge, edge,center,edge, edge,edge,edge);
    }
    static ItemStack[] grid(Object... cells) {
        if (cells.length != 9) throw new IllegalArgumentException("Expected a 3x3 recipe");
        ItemStack[] matrix = new ItemStack[9];
        for (int i = 0; i < matrix.length; i++) {
            Object cell = cells[i];
            if (cell != null) matrix[i] = cell instanceof Material ? new ItemStack((Material) cell) : ((ItemStack) cell).clone();
        }
        return matrix;
    }
    static SlimefunItemStack stack(String id, Material type, String name, String... lore) {
        return stack(id, new ItemStack(type), name, lore);
    }
    static SlimefunItemStack stack(String id, ItemStack type, String name, String... lore) {
        return new SlimefunItemStack("MOMOTECH_" + id, type, name, lore);
    }
    SlimefunItem component(ItemGroup group, SlimefunItemStack stack, RecipeType type, ItemStack[] recipe) {
        // Deny placement, not interaction: the altar and its pedestals still need the click.
        return usable(group, stack, type, recipe, e -> e.setUseItem(Event.Result.DENY));
    }
    SlimefunItem usable(ItemGroup group, SlimefunItemStack stack, RecipeType type, ItemStack[] recipe, ItemUseHandler use) {
        SlimefunItem result = new SlimefunItem(group, stack, type, recipe);
        result.addItemHandler(use);
        result.register(this);
        registered++;
        return result;
    }
    ItemStack item(String id, Material icon, String name, String lore, RecipeType type, ItemStack[] recipe) {
        return component(materials, stack(id, icon, name, "&7" + lore), type, recipe).getItem();
    }
    ItemStack machine(String id, ItemStack icon, String name, String hint, RecipeType type, ItemStack[] recipe,
                      int size, int[] inputs, int[] outputs, Consumer<BlockMenu> process) {
        SlimefunItem machine = new SlimefunItem(machines, stack(id, icon, name, "&7" + hint), type, recipe);
        install(this, machine, size, inputs, outputs, hint, process);
        registered++;
        return machine.getItem();
    }
}
