package port.momotech;

import io.github.thebusybiscuit.slimefun4.api.events.PlayerRightClickEvent;
import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import java.util.concurrent.ThreadLocalRandom;
import me.mrCookieSlime.Slimefun.api.BlockStorage;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import static me.mrCookieSlime.Slimefun.Lists.SlimefunItems.*;
import static port.momotech.Machine.*;
import static port.momotech.MomoTech.*;

final class Quantum {
    private final MomoTech plugin;
    private final ItemGroup group;
    private ItemStack entangled, particle, random;

    Quantum(MomoTech plugin) {
        this.plugin = plugin;
        group = plugin.group("quantum", Material.MAGMA_CREAM, "量子与永恒");
    }

    void register(ItemStack base) {
        ItemStack s = plugin.shell, a = plugin.alpha, b = plugin.beta, u = plugin.unstable, n = plugin.none;
        ItemStack q = plugin.usable(group, stack("QUANTUM", Material.SNOW_BALL, "&e量&6子",
            "&7在 Y≥250 处右键，消耗一个量子与当前等级", "&7纠缠量子将掉落在脚下，短暂失明"), TABLE,
            grid(s,s,s, a,Material.GOLD_INGOT,b, s,s,s), event -> {
                event.cancel();
                Player p = event.getPlayer();
                if (p.getLocation().getBlockY() < 250) {
                    p.sendMessage("§e请到 Y≥250 处使用量子。转换将清空等级！");
                    return;
                }
                if (!take(event)) return;
                p.setLevel(0);
                p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 1));
                p.getWorld().dropItem(p.getLocation(), entangled.clone());
            }).getItem();
        entangled = plugin.component(group, stack("QUANTUM1", Material.MAGMA_CREAM, "&a纠&b缠&e量&6子",
            "&7在 Y≥250 处右键使用量子获得"), INFO, middle(q)).getItem();
        ItemStack t = entangled;
        ItemStack box = plugin.usable(group, stack("BOX_OF_QUANTUM", Material.CHEST, "&a量&e子&6盒", "&7右键打开末影箱"),
            TABLE, grid(t,q,t, q,Material.ENDER_CHEST,q, t,q,t), event -> {
                event.cancel();
                Player p = event.getPlayer();
                p.openInventory(p.getEnderChest());
            }).getItem();
        plugin.machine("OPEN_BOX_ITEM", data(Material.STAINED_GLASS,10), "&d开盒器", "拆解量子盒，回收4个纠缠量子",
            TABLE, grid(t,s,t, s,s,s, n,n,n), 9, new int[]{1}, new int[]{7}, menu -> {
                if (box.isSimilar(menu.getItemInSlot(1)) && empty(menu.getItemInSlot(7))
                    && put(menu, new int[]{7}, t, 4)) consume(menu, 1);
            });
        plugin.usable(group, stack("PICKAXE", Material.DIAMOND_PICKAXE, "&e量&6子&c镐", "&7右键疾跑30秒"), TABLE,
            grid(q,q,q, null,s,null, null,s,null), event -> {
                event.cancel();
                event.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 600, 3));
            });
        SlimefunItemStack silk = stack("SILK_TOUCH_PICKAXE", Material.DIAMOND_PICKAXE, "&b纠&6缠&e量&6子&c镐");
        silk.addEnchantment(Enchantment.SILK_TOUCH, 1);
        plugin.component(group, silk, TABLE, grid(t,t,t, null,s,null, null,s,null));
        plugin.usable(group, stack("CLEAR", Material.IRON_INGOT, "&b量子清除器", "&7清除失明、隐身和加速"), TABLE,
            grid(s,s,s, s,Material.MILK_BUCKET,s, n,n,n), event -> {
                event.cancel();
                Player p = event.getPlayer();
                p.removePotionEffect(PotionEffectType.BLINDNESS);
                p.removePotionEffect(PotionEffectType.INVISIBILITY);
                p.removePotionEffect(PotionEffectType.SPEED);
            });
        ItemStack catcher = plugin.machine("RANDOM_QUANTUM_GENERATOR", data(Material.WOOL,7), "&b随机量子发生器",
            "打开菜单，点击不断移动的随机量子", TABLE,
            grid(u,u,u, ADVANCED_CIRCUIT_BOARD,REINFORCED_PLATE,ADVANCED_CIRCUIT_BOARD, q,q,q),
            54, NO_SLOTS, slots(0,54), this::shuffle);
        random = plugin.component(group, stack("RANDOM_QUANTUM", Material.CLAY_BALL, "&e随&b机&a量&3子",
            "&7在随机量子发生器中捕捉"), INFO, middle(catcher)).getItem();
        plugin.usable(group, stack("EXP", Material.EXP_BOTTLE, "&a经验 经验 很多经验", "&7右键消耗，获得20级"), TABLE,
            grid(null,null,null, a,random,b, null,null,null), event -> {
                event.cancel();
                if (take(event)) event.getPlayer().giveExpLevels(20);
            });
        ItemStack miner = plugin.machine("ETERNAL_MINING_MACHINE", data(Material.CONCRETE,7), "&b永恒矿机",
            "每个空增加1进度，完成后需求增加10%", ALTAR,
            grid(t,t,t, t,GPS_TRANSMITTER_3,random, random,random,random), 27, new int[]{10}, new int[]{16}, this::mine);
        particle = plugin.component(group, stack("FOREVER", data(Material.INK_SACK,4), "&a永恒粒子", "&7Forever..."),
            INFO, middle(miner)).getItem();
        ItemStack dozen = particle.clone();
        dozen.setAmount(12);
        plugin.component(group, stack("FOREVER_", Material.DIAMOND_BLOCK, "&b永恒奇点", "&7Forever..."),
            RecipeType.COMPRESSOR, grid(dozen,null,null, null,null,null, null,null,null));
        plugin.machine("EMPTY_SHELL_GENERATOR_I", data(Material.CONCRETE,0), "&d空生成器加强版", "无需输入，每次产生64个空",
            TABLE, grid(base,particle,base, base,n,base, n,n,n), 9, NO_SLOTS, OUTPUTS, menu -> put(menu, OUTPUTS, s, 64));
        plugin.usable(group, stack("FULL", Material.EGG, "&a饱和护符", "&7右键消耗，获得饱和效果"), TABLE,
            grid(n,Material.APPLE,n, a,particle,b, null,MAGIC_SUGAR,null), event -> {
                event.cancel();
                if (take(event)) event.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, 99999999, 1));
            });
    }

    private static boolean take(PlayerRightClickEvent event) {
        Player p = event.getPlayer();
        if (event.getHand() != EquipmentSlot.HAND) return false;
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (empty(hand) || !hand.isSimilar(event.getItem())) return false;
        ItemStack rest = hand.clone();
        rest.setAmount(hand.getAmount() - 1);
        p.getInventory().setItemInMainHand(empty(rest) ? null : rest);
        return true;
    }

    private void shuffle(BlockMenu menu) {
        if (menu.toInventory().getViewers().isEmpty()) return;
        // Remove only our own moving token. Never delete unrelated player items.
        int choice = -1, available = 0;
        for (int i = 0; i < 54; i++) {
            ItemStack current = menu.getItemInSlot(i);
            if (!empty(current)) {
                if (!random.isSimilar(current) || current.getAmount() != 1) continue;
                menu.replaceExistingItem(i, null);
            }
            if (ThreadLocalRandom.current().nextInt(++available) == 0) choice = i;
        }
        if (choice >= 0) put(menu, new int[]{choice}, random, 1);
    }

    private void mine(BlockMenu menu) {
        if (!plugin.shell.isSimilar(menu.getItemInSlot(10))) return;
        Location loc = menu.getLocation();
        int goal = integer(loc, "momo-goal", 150);
        int progress = integer(loc, "momo-progress", 0) + 1;
        if (progress >= goal) {
            if (!put(menu, new int[]{16}, particle, 1)) return;
            goal = (int) Math.min(1000000000L, goal * 11L / 10L);
            BlockStorage.addBlockInfo(loc, "momo-goal", Integer.toString(goal), false);
            progress = 0;
        }
        consume(menu, 10);
        BlockStorage.addBlockInfo(loc, "momo-progress", Integer.toString(progress), false);
        if (!menu.toInventory().getViewers().isEmpty()) {
            ItemStack bar = data(Material.STAINED_GLASS_PANE,5);
            ItemMeta meta = bar.getItemMeta();
            meta.setDisplayName("§a进度 " + progress + "/" + goal);
            bar.setItemMeta(meta);
            menu.replaceExistingItem(13, bar);
        }
    }

    private static int integer(Location loc, String key, int fallback) {
        String raw = BlockStorage.getLocationInfo(loc, key);
        if (raw == null) return fallback;
        try { return Integer.parseInt(raw); }
        catch (NumberFormatException badValue) { return fallback; }
    }
}
