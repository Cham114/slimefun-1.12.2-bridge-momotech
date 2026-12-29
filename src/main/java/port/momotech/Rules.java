package port.momotech;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import me.mrCookieSlime.CSCoreLibPlugin.Configuration.Config;
import me.mrCookieSlime.Slimefun.Objects.SlimefunItem.SlimefunItem;
import me.mrCookieSlime.Slimefun.api.BlockStorage;
import me.mrCookieSlime.Slimefun.api.energy.ChargableBlock;
import me.mrCookieSlime.Slimefun.api.energy.EnergyTicker;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import port.momotech.Advanced.Device;
import static port.momotech.Advanced.power;
import static port.momotech.Digital.roll;
import static port.momotech.Machine.*;
import static port.momotech.MomoTech.NO_SLOTS;

final class Rules {
    private static final int[] ROW = slots(1,8), BOTTOM = slots(19,26), OUT = {16};
    private static final int[] BATCH = IntStream.range(10,26).filter(i -> i != 17 && i != 18).toArray();
    private static final int[] STONE = IntStream.range(0,54).filter(i -> i % 9 != 8).toArray();
    private static final String[] METALS = "ALUMINUM MAGNESIUM COPPER GOLD SILVER LEAD TIN ZINC IRON".split(" ");
    private static final String[] MINERALS = "DIAMOND NETHERITE COAL EMERALD QUARTZ REDSTONE IRON GOLD LAPIS".split(" ");
    private static final String[] ALLOYS = ("BRONZE_INGOT DURALUMIN_INGOT BILLON_INGOT BRASS_INGOT STEEL_INGOT CORINTHIAN_BRONZE_INGOT "
        + "SYNTHETIC_DIAMOND NICKEL_INGOT COBALT_INGOT CARBONADO ALUMINUM_BRASS_INGOT SYNTHETIC_SAPPHIRE ALUMINUM_BRONZE_INGOT "
        + "DAMASCUS_STEEL_INGOT HARDENED_METAL_INGOT GOLD_24K REDSTONE_ALLOY GILDED_IRON SYNTHETIC_EMERALD REINFORCED_ALLOY_INGOT").split(" ");
    private static final String[] MONSTERS = {
        "$BONE $CARROT_ITEM $POTATO_ITEM $STRING $IRON_INGOT $SULPHUR $ROTTEN_FLESH $SPIDER_EYE $GLOWSTONE_DUST $REDSTONE $STICK $GLASS_BOTTLE",
        "$RAW_FISH $RAW_FISH:1 $RAW_FISH:3 $RAW_FISH:2 $PRISMARINE_CRYSTALS $PRISMARINE_SHARD $INK_SACK",
        "$ROTTEN_FLESH $GOLD_INGOT $GOLD_NUGGET", "$EYE_OF_ENDER $ENDER_PEARL", "$SULPHUR", "$ROTTEN_FLESH @COPPER_INGOT",
        "$RAW_BEEF $RAW_CHICKEN $MUTTON $LEATHER $FEATHER $WOOL $PORK $EGG", "$SLIME_BALL $SLIME_BLOCK", "$BLAZE_POWDER $BLAZE_ROD", "$MAGMA_CREAM"
    };
    private final Advanced a;
    final List<Job> condense = new ArrayList<>();
    private final List<Job> quantum = new ArrayList<>(), compress = new ArrayList<>(), magnet = new ArrayList<>(),
        entropy = new ArrayList<>(), rebuild = new ArrayList<>(), reactor = new ArrayList<>();

    Rules(Advanced a) { this.a = a; }

    static final class Job {
        final ItemStack input, output;
        final int count, ticks;
        Job(ItemStack input, ItemStack output, int count, int ticks) {
            this.input = input;
            this.output = output;
            this.count = count;
            this.ticks = ticks;
        }
    }

    private void add(List<Job> list, String source, int amount, String result, int count, int ticks) {
        ItemStack input = a.item(source).clone();
        input.setAmount(amount);
        list.add(new Job(input, a.item(result), count, ticks));
    }

    void prepare() {
        add(quantum,"QUANTUM",1,"ENERGY_QUANTUM",1,3);
        add(quantum,"ENERGY_INGOT",32,"QUANTUM1",1,120);
        add(compress,"FOREVER",12,"FOREVER_",1,5);
        add(compress,"PROTON",16,"PROTON_INGOT",1,5);
        add(compress,"ZYGOTE",32,"ZYGOTE_INGOT",1,5);
        add(magnet,"ELECTRICITY_MAGNET",1,"@ELECTRO_MAGNET",8,2);
        add(magnet,"REAL_MAGNET",2,"@ELECTRO_MAGNET",1,2);
        add(reactor,"@URANIUM",1,"@NEPTUNIUM",8,1);
        add(reactor,"@NEPTUNIUM",1,"@PLUTONIUM",8,1);
        chain(entropy,180,"$COAL $IRON_INGOT $GOLD_INGOT $DIAMOND $NETHER_STAR");
        for (List<Job> list : java.util.Arrays.asList(entropy,rebuild)) {
            int time = list == entropy ? 180 : 3;
            chain(list,time,"$WATER_BUCKET $ICE $PACKED_ICE");
            chain(list,time,"$LAVA_BUCKET $MAGMA_CREAM $SLIME_BALL");
            chain(list,time,"TOKEN_1 TOKEN_3 TOKEN_2 TOKEN_1");
            chain(list,time,"$SAPLING $SAPLING:1 $SAPLING:2 $SAPLING:3 $SAPLING:4 $SAPLING:5");
            chain(list,time,"$GRASS $RED_ROSE:5 $RED_ROSE:7 $RED_ROSE:4 $RED_ROSE:6 $YELLOW_FLOWER $RED_ROSE:1");
            chain(list,time,"$DOUBLE_PLANT:5 $DOUBLE_PLANT:1 $RED_ROSE:3 $RED_ROSE:8 $DOUBLE_PLANT");
            add(list,"$IRON_BLOCK",1,"@BASIC_CIRCUIT_BOARD",1,60);
        }
    }

    private void chain(List<Job> list, int ticks, String text) {
        String[] sequence = text.split(" ");
        for (int i = 1; i < sequence.length; i++) add(list,sequence[i-1],1,sequence[i],1,ticks);
    }

    private Device processor(String hint, List<Job> jobs, int cost, boolean fast) {
        boolean fission = jobs == reactor;
        int input = fission ? 1 : 10;
        int[] outputs = fission ? slots(4,8) : OUT;
        return new Device(hint + " · " + cost + " J/t",fission ? 9 : 27,new int[]{input},outputs,
            fission ? 100000 : jobs == quantum ? 2000000 : 1000000, m -> {
            ItemStack s = m.getItemInSlot(input);
            if (empty(s)) return;
            for (int i = 0; i < jobs.size(); i++) {
                Job job = jobs.get(i);
                if (!job.input.isSimilar(s) || s.getAmount() < job.input.getAmount()) continue;
                boolean fits = false;
                for (int slot : outputs) {
                    ItemStack old = m.getItemInSlot(slot);
                    if (empty(old) || (job.output.isSimilar(old) && old.getAmount() + job.count <= old.getMaxStackSize())) fits = true;
                }
                if (!fits || !power(m,cost)) return;
                int ticks = fast ? 1 : job.ticks;
                if (ticks > 1) {
                    String key = "momo-step";
                    int code = read(m,key);
                    int step = (code / 1000 == i ? code % 1000 : 0) + 1;
                    write(m,key,step < ticks ? i * 1000 + step : 0);
                    if (step < ticks) return;
                }
                if (put(m,outputs,job.output,job.count)) {
                    ItemStack remaining = s.clone();
                    remaining.setAmount(s.getAmount() - job.input.getAmount());
                    m.replaceExistingItem(input,empty(remaining) ? null : remaining);
                }
                return;
            }
        });
    }

    private static int read(BlockMenu m, String key) {
        String text = BlockStorage.getLocationInfo(m.getLocation(),key);
        return text == null ? 0 : Integer.parseInt(text);
    }
    private static void write(BlockMenu m, String key, int n) {
        BlockStorage.addBlockInfo(m.getBlock(),key,Integer.toString(n),false);
    }

    private Device generate(String hint, int cost, int count, String pool) {
        String[] keys = pool.split(" ");
        return new Device(hint,9,NO_SLOTS,ROW,cost > 0 ? 100000 : 0,m -> {
            if (cost > 0 && ChargableBlock.getCharge(m.getBlock()) < cost) return;
            ItemStack result = a.item(keys[roll(keys.length)]);
            if (put(m,ROW,result,Math.min(count,result.getMaxStackSize()))) power(m,cost);
        });
    }

    private Device shine(boolean fast) {
        int[] inputs = fast ? new int[]{1} : ROW;
        int[] outputs = fast ? slots(3,9) : BOTTOM;
        return new Device("钻石镐 · Y≤10暗，Y≥245光 · " + (fast ? "51%" : "1%"),fast ? 9 : 27,inputs,outputs,100000,m -> {
            int y = m.getLocation().getBlockY();
            int cost = fast ? 5000 : 500;
            if ((y > 10 && y < 245) || ChargableBlock.getCharge(m.getBlock()) < cost) return;
            for (int slot : inputs) {
                if (!a.is(m,slot,"$DIAMOND_PICKAXE")) continue;
                ItemStack output = a.item(roll(100) < (fast ? 51 : 1) ? y <= 10 ? "DARK" : "SHINE" : "EMPTY_SHELL");
                if (put(m,outputs,output,1)) {
                    power(m,cost);
                    consume(m,slot);
                }
                return;
            }
        });
    }

    private static String dust(int i) { return "@" + METALS[i] + "_DUST"; }
    private Device grind(int index) {
        return new Device("消耗整格普通圆石 → 64矿粉 · 15000 J",27,ROW,BOTTOM,100000,m -> {
            if (ChargableBlock.getCharge(m.getBlock()) < 15000) return;
            for (int i : ROW) {
                if (!a.is(m,i,"$COBBLESTONE")) continue;
                if (put(m,BOTTOM,a.item(dust(index == 0 ? roll(9) : index - 1)),64)) {
                    power(m,15000);
                    m.replaceExistingItem(i,null);
                }
                return;
            }
        });
    }

    private void cast(BlockMenu m) {
        for (int i : ROW) {
            ItemStack raw = m.getItemInSlot(i);
            if (empty(raw)) continue;
            for (int j = 0; j < METALS.length; j++) {
                if (!a.is(m,i,dust(j))) continue;
                String result = j == 3 ? "@GOLD_4K" : j == 8 ? "$IRON_INGOT" : "@" + METALS[j] + "_INGOT";
                if (put(m,BATCH,a.item(result),raw.getAmount())) m.replaceExistingItem(i,null);
                break;
            }
        }
    }

    // Inventory access stays on the synchronous machine ticker. The grid only reads its charge buffer.
    private Device source(String hint, int capacity, int output, int duration, String... fuel) {
        Device d = new Device(hint,9,fuel.length == 0 ? NO_SLOTS : new int[]{4},NO_SLOTS,capacity,m -> {
            int charge = ChargableBlock.getCharge(m.getBlock());
            if (charge >= capacity) return;
            if (fuel.length > 0) {
                int left = read(m,"momo-fuel");
                if (left <= 0) {
                    boolean ok = false;
                    for (String id : fuel) if (a.is(m,4,id)) { ok = true; break; }
                    if (!ok) return;
                    consume(m,4);
                    left = duration;
                }
                write(m,"momo-fuel",left-1);
            }
            ChargableBlock.setCharge(m.getBlock(),charge + Math.min(capacity-charge,output));
        });
        d.source = new EnergyTicker() {
            @Override public double generateEnergy(Location l, SlimefunItem item, Config data) { return ChargableBlock.getCharge(l); }
            @Override public boolean explode(Location l) { return false; }
        };
        return d;
    }

    Device device(String id) {
        int family = id.charAt(id.length()-1) - '0';
        if (id.startsWith("MONSTER_GENERATOR")) return generate("随机掉落物 · 15000 J",15000,32,MONSTERS[family]);
        if (id.startsWith("RULE_DUST_GENERATOR")) return grind(family);
        switch (id) {
            case "CONSTRUCTOR": return processor("64精华材料或32规则锭",condense,900,false);
            case "RULE_CONSTRUCTOR": return processor("每刻完成一次凝聚",condense,900,true);
            case "ENERGY_QUANTUM_GENERATOR": return processor("量子3刻 / 32充能锭120刻",quantum,1000000,false);
            case "SPECIAL_THINGS_CONSTRUCTOR": return processor("12永恒粒子/16质子/32合子",compress,200,false);
            case "MAGNET_GENERATOR": return processor("电磁铁或2磁铁换核心电磁铁",magnet,500,false);
            case "ENTROPY_RECONSTRUCT": return processor("煤→铁→金→钻石；凭证循环",entropy,500,false);
            case "RULE_RECONSTRUCT": return processor("高速重组冰、树苗、凭证等",rebuild,5000,false);
            case "RULE_REACTOR": return processor("铀→8镎，镎→8钚",reactor,5000,false);
            case "DIAMOND_PICKAXE_GENERATOR": return generate("每刻生产一把钻石镐",0,1,"$DIAMOND_PICKAXE");
            case "COMMAND_BLOCK_GENERATOR": return generate("随机生成三类无指令凭证",0,1,"TOKEN_1 TOKEN_2 TOKEN_3");
            case "UNCONTROLLABLE_GENERATOR": return generate("每次生产48不可控空",0,48,"UNCONTROLLABLE_EMPTY_");
            case "FINAL_C_": return generate("每次生产8个50重压缩圆石",0,8,"COBBLESTONE49");
            case "RULE_CREATIVE_GENERATOR": return generate("α或β · 100000 J",100000,1,"CREATIVE CREATIVE_I");
            case "RULE_MINERAL_GENERATOR": return generate("64随机矿物 · 15000 J",15000,64,"$INK_SACK:4 $REDSTONE $EMERALD $DIAMOND $QUARTZ $GOLD_INGOT @COPPER_INGOT $IRON_INGOT $NETHER_STAR $COAL $COBBLESTONE");
            case "RULE_MINERAL_BLOCK_GENERATOR": return generate("16随机矿块 · 15000 J",15000,16,"$LAPIS_BLOCK $REDSTONE_BLOCK $EMERALD_BLOCK $DIAMOND_BLOCK $QUARTZ_BLOCK $GOLD_BLOCK $IRON_BLOCK $COAL_BLOCK $COBBLESTONE");
            case "SHINE_AND_DARK_CONSTRUCTOR": return shine(false);
            case "RULE_SHINE_AND_DARK_CONSTRUCTOR": return shine(true);
            case "FINAL_INGOT_GENERATOR": return new Device("九种粉末整组制锭",27,ROW,BATCH,0,this::cast);
            case "INGOT_CONSTRUCTOR": return new Device("1金属因子→32随机合金或宝石",54,slots(9,18),slots(36,45),0,m -> {
                for (int i = 9; i < 18; i++) if (a.is(m,i,"METAL_STAR")) {
                    if (put(m,slots(36,45),a.item("@" + ALLOYS[roll(ALLOYS.length)]),32)) consume(m,i);
                    return;
                }
            });
            case "ORE_COLLECTOR": return new Device("随机4个叁重压缩矿物",36,NO_SLOTS,slots(0,27),0,m ->
                put(m,slots(0,27),a.item("MINERAL_" + MINERALS[roll(9)] + "_BLOCK_III"),4));
            case "COBBLESTONE_GENERATOR_FINAL": return new Device("每刻填满48格圆石",54,NO_SLOTS,STONE,0,m -> {
                for (int i : STONE) if (empty(m.getItemInSlot(i))) put(m,new int[]{i},a.item("$COBBLESTONE"),64);
            });
            case "FINAL_CAPITAL": return new Device("容量 2000000000 J",9,NO_SLOTS,NO_SLOTS,-2000000000,m -> {
                if (m.toInventory().getViewers().isEmpty()) return;
                ItemStack pane = m.getItemInSlot(4).clone();
                ItemMeta meta = pane.getItemMeta();
                meta.setDisplayName("§a已储存 " + ChargableBlock.getCharge(m.getBlock()) + " J");
                pane.setItemMeta(meta);
                m.replaceExistingItem(4,pane);
            });
            case "FINAL_ENERGY_GENERATOR": return source("无需燃料 · 1 J/t",10,1,0);
            case "GENERATOR": return source("煤炭 · 6000 J/t ×60",1000000,6000,60,"$COAL");
            case "ORDINARY_GENERATOR": return source("光、暗或黄油 · 500 J/t ×6000",1000000,500,6000,"SHINE","DARK","@BUTTER");
            case "SHINE_AND_DARK_GENERATOR": return source("钻石 · 20000 J/t ×1000",1000000,20000,1000,"$DIAMOND");
            case "CREATIVE_GENERATOR": return source("绿宝石 · 99999999 J/t ×99999999",666666666,99999999,99999999,"$EMERALD");
            case "FINAL_GENERATOR": return source("规则锭 · 800000000 J/t ×600000",1600000000,800000000,600000,"INFINITY");
            default: throw new IllegalArgumentException("Unknown machine " + id);
        }
    }
}
