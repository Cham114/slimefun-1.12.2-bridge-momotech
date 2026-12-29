package port.momotech;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import static me.mrCookieSlime.Slimefun.Lists.SlimefunItems.*;
import static port.momotech.MomoTech.*;

/** Build 9's AbstractEasyGeneratorGUI family. Single roll per SF tick, no electricity. */
final class Generators {
    private final MomoTech plugin;
    private final ItemGroup group;
    private final ItemStack star;

    Generators(MomoTech plugin) {
        this.plugin = plugin;
        group = plugin.group("ordinary", Material.SEA_LANTERN, "一体机");
        SlimefunItem capacitor = SlimefunItem.getById("ENERGIZED_CAPACITOR");
        ItemStack cap = capacitor == null ? CARBONADO_EDGED_CAPACITOR : capacitor.getItem();
        ItemStack u = plugin.unstable;
        star = plugin.item("STAR_OF_ALL", Material.NETHER_STAR, "&b一体机核心", "用于合成大部分一体机", TABLE,
            grid(u,u,u, REINFORCED_PLATE,cap,REINFORCED_PLATE, BASIC_CIRCUIT_BOARD,ADVANCED_CIRCUIT_BOARD,BASIC_CIRCUIT_BOARD));
    }

    void register() {
        ItemStack u = plugin.unstable;
        ItemStack cobble = add("STONE_GENERATOR_I", "定向圆石生成器", Material.COBBLESTONE,
            pattern(star, u, Material.COBBLESTONE, Material.IRON_PICKAXE), 8, Material.COBBLESTONE);
        add("STONE_GENERATOR_II", "压缩圆石生成器", Material.SNOW_BLOCK, ring(cobble, null), 64, Material.COBBLESTONE);
        add("STONE_GENERATOR", "石质生成器", Material.STONE, pattern(Material.STONE), 8,
            Material.STONE, Material.COBBLESTONE, data(Material.STONE,1), data(Material.STONE,3), data(Material.STONE,5));
        add("SAND_GENERATOR", "沙质生成器", Material.SANDSTONE, pattern(Material.SAND), 8,
            Material.SAND, data(Material.SAND,1), Material.GRAVEL, Material.SOUL_SAND);
        add("GLASS_GENERATOR", "定向玻璃生成器", Material.GLASS, pattern(Material.GLASS), 8, Material.GLASS);
        add("FISH_GENERATOR", "自动捕鱼器", Material.SEA_LANTERN, pattern(Material.FISHING_ROD), 1,
            Material.RAW_FISH, data(Material.RAW_FISH,1), data(Material.RAW_FISH,3), data(Material.RAW_FISH,2));
        add("FLINT_GENERATOR", "燧石生成器", Material.GOLD_ORE, pattern(Material.FLINT_AND_STEEL), 4, Material.FLINT);
        add("CHEST_GENERATOR", "箱子生成器", Material.LOG, pattern(Material.ENDER_CHEST), 1, Material.CHEST);
        add("LINE_GENERATOR", "线生成器", Material.WOOL, pattern(Material.STRING), 3, Material.STRING);
        add("SPIDER_EYE_GENERATOR", "蜘蛛眼生成器", Material.NETHER_BRICK, pattern(Material.SPIDER_EYE), 2, Material.SPIDER_EYE);
        add("ICE_GENERATOR", "冰生成器", Material.PACKED_ICE, pattern(star,u,Material.WATER_BUCKET,plugin.shell), 1, Material.ICE);
        add("SEA_ITEM_GENERATOR", "海晶生成器", Material.PRISMARINE, pattern(LARGE_CAPACITOR,u,Material.DIAMOND_SPADE,u), 8,
            Material.SEA_LANTERN, data(Material.PRISMARINE,2), Material.PRISMARINE, Material.PRISMARINE_CRYSTALS, Material.PRISMARINE_SHARD);
        add("STONES_GENERATOR", "石块生成器", Material.SNOW_BLOCK, pattern(star,u,STONE_CHUNK,star), 8, STONE_CHUNK);
        add("C_GENERATOR", "碳生成器", Material.COAL_BLOCK, pattern(CARBON), 1, CARBON);
        add("DUST_GENERATOR", "矿粉生成器", Material.HARD_CLAY, pattern(star,CARBONADO_EDGED_CAPACITOR,Material.GRAVEL,u), 6,
            ALUMINUM_DUST, COPPER_DUST, GOLD_DUST, LEAD_DUST, IRON_DUST, SILVER_DUST, TIN_DUST, ZINC_DUST, MAGNESIUM_DUST);
    }

    private ItemStack[] pattern(Object middle) { return pattern(star, plugin.unstable, middle, plugin.unstable); }

    private ItemStack[] pattern(Object top, Object side, Object middle, Object bottom) {
        return grid(plugin.beta,top,plugin.alpha, side,middle,side, plugin.alpha,bottom,plugin.beta);
    }

    private ItemStack add(String id, String name, Material icon, ItemStack[] recipe, int count, Object... pool) {
        ItemStack[] outputs = new ItemStack[pool.length];
        for (int i = 0; i < pool.length; i++) {
            Object o = pool[i];
            outputs[i] = o instanceof Material ? new ItemStack((Material) o) : ((ItemStack) o).clone();
        }
        String rate = "每个粘液刻" + (pool.length == 1 ? "生产 " : "随机生产 ") + count + " 个";
        SlimefunItem generator = new SlimefunItem(group, stack(id, icon, "&e" + name, "&7" + rate), TABLE, recipe);
        Machine.install(plugin, generator, 9, NO_SLOTS, OUTPUTS, rate, menu -> {
            ItemStack output = outputs[ThreadLocalRandom.current().nextInt(outputs.length)];
            Machine.put(menu, OUTPUTS, output, count);
        });
        plugin.registered++;
        return generator.getItem();
    }
}
