package port.momotech;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;
import me.mrCookieSlime.Slimefun.api.energy.ChargableBlock;
import me.mrCookieSlime.Slimefun.api.energy.EnergyNet;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import static port.momotech.Machine.*;
import static port.momotech.MomoTech.*;

/** Entries in advanced.txt are sorted by crafting dependencies. */
final class Advanced {
    static final int[] OUTPUT_ROW = slots(10,17);
    final MomoTech plugin;
    final Digital digital = new Digital(this);
    final Rules rules = new Rules(this);
    private final Replication copy = new Replication(this);
    private final Map<String,ItemStack> cache = new HashMap<>();
    private final ItemGroup components, devices, industry;
    private RecipeType constructor, charger;

    Advanced(MomoTech plugin) {
        this.plugin = plugin;
        components = plugin.group("components", Material.QUARTZ, "数字与规则材料");
        devices = plugin.group("devices", Material.BOOKSHELF, "运算与终局机器");
        industry = plugin.group("industry", Material.GOLD_ORE, "规则工业");
    }

    void register() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(plugin.getResource("advanced.txt"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] fields = line.split("\\|", -1);
                register(fields[0], fields[1], vanilla(fields[2]), fields[3], fields[4]);
            }
        } catch (IOException e) { throw new IllegalStateException("Cannot read MomoTech recipes", e); }
        rules.prepare();
    }

    static ItemStack vanilla(String key) {
        String[] parts = key.split(":");
        return data(Material.valueOf(parts[0]), parts.length > 1 ? Integer.parseInt(parts[1]) : 0);
    }

    ItemStack item(String key) {
        ItemStack stack = cache.get(key);
        if (stack != null) return stack;
        if (key.startsWith("$")) stack = vanilla(key.substring(1));
        else {
            String id = key.startsWith("@") ? key.substring(1) : "MOMOTECH_" + key;
            SlimefunItem registered = SlimefunItem.getById(id);
            if (registered == null) throw new IllegalStateException("Missing recipe ingredient: " + id);
            stack = registered.getItem();
        }
        cache.put(key, stack);
        return stack;
    }

    boolean is(BlockMenu m, int slot, String id) {
        return item(id).isSimilar(m.getItemInSlot(slot));
    }

    static boolean power(BlockMenu m, int cost) {
        if (cost == 0) return true;
        int charge = ChargableBlock.getCharge(m.getBlock());
        if (charge < cost) return false;
        ChargableBlock.setCharge(m.getBlock(), charge - cost);
        return true;
    }

    private ItemStack[] recipe(String text) {
        String[] rows = text.split(" ");
        if (rows.length != 9) throw new IllegalArgumentException(text);
        ItemStack[] recipe = new ItemStack[9];
        for (int i = 0; i < 9; i++) {
            if (rows[i].equals("-")) continue;
            String[] parts = rows[i].split("\\*");
            recipe[i] = item(parts[0]).clone();
            if (parts.length == 2) recipe[i].setAmount(Integer.parseInt(parts[1]));
        }
        return recipe;
    }

    private void register(String id, String name, ItemStack icon, String kind, String cells) {
        RecipeType type;
        switch (kind.substring(1)) {
            case "T": type = TABLE; break;
            case "A": type = ALTAR; break;
            case "W": type = RecipeType.MAGIC_WORKBENCH; break;
            case "SMELTERY": type = RecipeType.SMELTERY; break;
            case "COMPRESSOR": type = RecipeType.COMPRESSOR; break;
            case "N": type = INFO; break;
            case "rc": type = constructor; break;
            case "rc2": type = charger; break;
            default: throw new IllegalArgumentException(kind);
        }
        ItemStack[] matrix = kind.equals("IN") ? middle(item(cells)) : recipe(cells);
        if (kind.startsWith("I")) {
            String lore = hint(id);
            SlimefunItemStack s = stack(id, icon, "&b" + name, lore.isEmpty() ? new String[0] : new String[]{lore});
            cache.put(id, plugin.component(components, s, type, matrix).getItem());
            if (kind.equals("Irc")) rules.condense.add(new Rules.Job(matrix[0], item(id), 1, id.equals("RULE_STAR") ? 30 : 10));
            return;
        }
        Device d = device(id);
        SlimefunItemStack s = stack(id, icon, "&d" + name, "&7" + d.hint);
        SlimefunItem machine = new SlimefunItem(id.startsWith("RULE_") || id.startsWith("MONSTER_") ? industry : devices, s, type, matrix);
        if (d.source != null) machine.toLegacy().addItemHandler(d.source);
        Machine.install(plugin, machine, d.size, d.in, d.out, d.hint, d.process);
        plugin.registered++;
        cache.put(id, machine.getItem());
        if (id.equals("CONSTRUCTOR")) constructor = new RecipeType(new NamespacedKey(plugin,"constructor"), machine.getItem());
        if (id.equals("ENERGY_QUANTUM_GENERATOR")) charger = new RecipeType(new NamespacedKey(plugin,"energy_quantum"), machine.getItem());
        if (machine.isDisabled()) return;
        if (d.capacity < 0) {
            ChargableBlock.registerCapacitor(machine.getId(), -d.capacity);
            EnergyNet.registerComponent(machine.getId(), EnergyNet.NetworkComponent.DISTRIBUTOR);
        } else if (d.capacity > 0) {
            ChargableBlock.registerChargableBlock(machine.getId(), d.capacity, d.source == null);
            if (d.source == null) EnergyNet.registerComponent(machine.getId(), EnergyNet.NetworkComponent.CONSUMER);
        }
    }

    private String hint(String id) {
        switch (id) {
            case "DIGITAL": return "&f0.0";
            case "ID_CARD": return "&fID:";
            case "LETTER": return "&fA";
            case "NUMBER_BUG": return "&7除以零";
            case "NUMBER_BUG_I": return "&7超过四位小数";
            case "NUMBER_BUG_II": return "&7服务器今日 yyyyMMdd ÷ 100";
            case "NUMBER_BUG_III": return "&7结果 ≥ 16777216";
            case "NUMBER_BUG_IV": return "&7结果 ≤ -16777216";
            case "NUMBER_BUG_V": return "&7正数越大越容易出现，试试 100000 × 100000";
            case "PROTON": return "&7质合子电容结算时电量为质数";
            case "ZYGOTE": return "&7质合子电容结算时电量不是质数";
            case "BUG_CRYSTAL": return "&7六种BUG均有，填满45组";
            case "CREATIVE__": return "&7α、β均有，填满45组";
            case "CREATIVE_II": return "&745组不可控空，成功率50%";
            case "QUANTITY_ITEM": return "&745格全部放物品，至少一格不足64，概率1/2001，失败也消耗！";
            case "FINAL_ITEM": return "&745组终极之心";
            case "FINAL_RULE": return "&745组Resource";
            case "COMMAND_BLOCK1": case "COMMAND_BLOCK2": case "COMMAND_BLOCK3": return "&745组对应的命令方块凭证";
            default: return "";
        }
    }

    static final class Device {
        final String hint;
        final int size, capacity;
        final int[] in, out;
        final Consumer<BlockMenu> process;
        me.mrCookieSlime.Slimefun.api.energy.EnergyTicker source;
        Device(String hint, int size, int[] in, int[] out, int capacity, Consumer<BlockMenu> process) {
            this.hint = hint;
            this.size = size;
            this.in = in;
            this.out = out;
            this.capacity = capacity;
            this.process = process;
        }
    }

    private Device device(String id) {
        switch (id) {
            case "PARTICLE_CONSTRUCTOR": return new Device("5000 J · 质数产质子，否则合子，随机耗电",18,NO_SLOTS,OUTPUT_ROW,-5000,digital::particles);
            case "DIGITAL_GENERATOR": return new Device("数字的整数部分转为电量",18,OUTPUT_ROW,NO_SLOTS,-16777216,digital::battery);
            case "DIGITAL_CONSTRUCTOR": case "SYMBOL_GENERATOR":
                boolean symbol = id.equals("SYMBOL_GENERATOR");
                return new Device("每个空 + 2000 J → " + (symbol ? "四则符号" : "数字0至10"),54,slots(9,18),slots(36,45),100000,m -> digital.generate(m,symbol));
            case "INCREMENT": return new Device("左数 + 右数",27,new int[]{10,13},new int[]{16},0,m -> digital.calculate(m,true));
            case "ORDINARY_NUMBER_COMBINATOR": return new Device("左数、运算符、右数",27,slots(10,13),new int[]{16},0,m -> digital.calculate(m,false));
            case "QUANTITY_CONSTRUCTOR": return new Device("45格满组量化；非满组抽奖会吞物！",54,slots(0,45),new int[]{49},0,digital::quantify);
            case "LETTER_CONSTRUCTOR": case "ID_PUTTER": case "ID_CHANGER": case "RANDOM_COPIER": case "FINAL_COPIER": return copy.device(id);
            default: return rules.device(id);
        }
    }
}
