package port.momotech;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import me.mrCookieSlime.Slimefun.api.BlockStorage;
import me.mrCookieSlime.Slimefun.api.energy.ChargableBlock;
import me.mrCookieSlime.Slimefun.api.energy.EnergyNet;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;

import static me.mrCookieSlime.Slimefun.Lists.SlimefunItems.*;
import static port.momotech.MomoTech.*;

final class Magnetizer {
    private static final String ID = "MOMOTECH_MAGNETIZE";
    private static final int[] OUTPUT = {16};
    private final ItemStack iron = new ItemStack(Material.IRON_BLOCK);
    private final ItemStack magnet;

    Magnetizer(MomoTech plugin, ItemGroup materials) {
        ItemStack coil = plugin.item("COIL", Material.STRING, "&d线圈", "电磁铁材料", TABLE, ring(COPPER_INGOT, plugin.shell));
        ItemStack core = plugin.item("IRON_STAR", Material.GLASS_BOTTLE, "&f&l铁芯", "电磁铁材料", TABLE, ring(iron, STEEL_INGOT));
        ItemStack em = plugin.item("ELECTRICITY_MAGNET", Material.GOLD_BLOCK, "&d这才是合理的电磁铁!", "磁化机材料", TABLE, ring(coil, core));
        ItemStack machine = plugin.machine("MAGNETIZE", iron, "&d磁化机", "铁块 → 磁铁，3个粘液刻，每刻200 J", TABLE,
            grid(ELECTRIC_MOTOR,ELECTRO_MAGNET,ELECTRIC_MOTOR, em,em,em, plugin.none,plugin.unstable,plugin.none),
            27, new int[]{10}, OUTPUT, this::process);
        ChargableBlock.registerChargableBlock(ID, 1000000, true);
        EnergyNet.registerComponent(ID, EnergyNet.NetworkComponent.CONSUMER);
        RecipeType type = new RecipeType(new NamespacedKey(plugin, "magnetize"), machine);
        magnet = plugin.component(materials, stack("REAL_MAGNET", Material.IRON_BLOCK, "&e这才是合理的磁铁!"),
            type, grid(iron,null,null, null,null,null, null,null,null)).getItem();
    }

    private void process(BlockMenu menu) {
        if (!iron.isSimilar(menu.getItemInSlot(10))) return;
        ItemStack result = menu.getItemInSlot(16);
        if (!Machine.empty(result) && (!magnet.isSimilar(result) || result.getAmount() >= result.getMaxStackSize())) return;
        Block block = menu.getBlock();
        int charge = ChargableBlock.getCharge(block);
        if (charge < 200) return;
        String saved = BlockStorage.getLocationInfo(menu.getLocation(), "momo-magnet");
        int progress = "2".equals(saved) ? 2 : "1".equals(saved) ? 1 : 0;
        if (++progress == 3) {
            if (!Machine.put(menu, OUTPUT, magnet, 1)) return;
            Machine.consume(menu, 10);
            progress = 0;
        }
        ChargableBlock.setCharge(block, charge - 200);
        BlockStorage.addBlockInfo(block, "momo-magnet", Integer.toString(progress), false);
    }
}
