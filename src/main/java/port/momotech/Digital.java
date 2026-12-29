package port.momotech;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import me.mrCookieSlime.Slimefun.api.BlockStorage;
import me.mrCookieSlime.Slimefun.api.energy.ChargableBlock;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import static port.momotech.Machine.*;

/** Build 9's variable-value items keep their identity; only the first lore line varies. */
final class Digital {
    static final String[] BUG = {"NUMBER_BUG", "NUMBER_BUG_I", "NUMBER_BUG_II", "NUMBER_BUG_III", "NUMBER_BUG_IV", "NUMBER_BUG_V"};
    static final String[] OP = {"SYMBOL_ADDITION", "SYMBOL_SUBTRACTION", "SYMBOL_MULTIPLICATION", "SYMBOL_DIVISION"};
    private static final int MAX = 1 << 24;
    private static final int[] OUT = {16};
    private final DecimalFormat format = new DecimalFormat("#0.0###", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private final Advanced a;

    Digital(Advanced a) { this.a = a; }

    static int roll(int bound) { return ThreadLocalRandom.current().nextInt(bound); }

    ItemStack tagged(String key, String text) {
        ItemStack item = a.item(key).clone();
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.getLore();
        lore.set(0, "§f" + text);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    String value(ItemStack item, String key) {
        if (empty(item) || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        if (!meta.hasLore() || !("MOMOTECH_" + key).equals(meta.getLocalizedName())) return null;
        String raw = meta.getLore().get(0);
        if (!raw.startsWith("§f") || raw.length() > 72) return null;
        String text = raw.substring(2);
        return tagged(key, text).isSimilar(item) ? text : null;
    }

    private Double number(ItemStack item) {
        String raw = value(item, "DIGITAL");
        if (raw == null || !raw.matches("-?[0-9]{1,8}\\.[0-9]{1,4}")) return null;
        double x = Double.parseDouble(raw);
        return Math.abs(x) < MAX ? x : null;
    }

    void generate(BlockMenu menu, boolean symbol) {
        int input = 9, target = 36;
        while (input < 18 && !a.is(menu, input, "EMPTY_SHELL")) input++;
        while (target < 45 && !empty(menu.getItemInSlot(target))) target++;
        if (input == 18 || target == 45 || !Advanced.power(menu, 2000)) return;
        int r = roll(101);
        ItemStack result = symbol ? a.item(OP[r <= 20 ? 3 : r <= 45 ? 1 : r <= 70 ? 2 : 0]).clone()
            : tagged("DIGITAL", roll(11) + ".0");
        menu.replaceExistingItem(target, result);
        consume(menu, input);
    }

    private ItemStack result(double x, double y, int op) {
        if (op == 3 && y == 0) return a.item(BUG[0]);
        double n = op == 0 ? x + y : op == 1 ? x - y : op == 2 ? x * y : x / y;
        // Spigot has no TPS API. Keep the online-player multiplier and use nominal TPS.
        if (roll(20 * MAX * 6 + 1) <= Bukkit.getOnlinePlayers().size() * n) return a.item(BUG[5]);
        if (n >= MAX) return a.item(BUG[3]);
        if (n <= -MAX) return a.item(BUG[4]);
        LocalDate today = LocalDate.now();
        int date = today.getYear() * 10000 + today.getMonthValue() * 100 + today.getDayOfMonth();
        if (n == date / 100.0) return a.item(BUG[2]);
        double scaled = n * 10000.0;
        if (Math.abs(scaled - (long) scaled) > 1E-10) return a.item(BUG[1]);
        return tagged("DIGITAL", format.format(n));
    }

    void calculate(BlockMenu menu, boolean increment) {
        if (!empty(menu.getItemInSlot(16))) return;
        int right = increment ? 13 : 12;
        Double x = number(menu.getItemInSlot(10)), y = number(menu.getItemInSlot(right));
        if (x == null || y == null) return;
        int op = 0;
        if (!increment) while (op < OP.length && !a.is(menu, 11, OP[op])) op++;
        if (op == OP.length || !put(menu, OUT, result(x, y, op), 1)) return;
        consume(menu, 10);
        if (!increment) consume(menu, 11);
        consume(menu, right);
    }

    void battery(BlockMenu menu) {
        int charge = ChargableBlock.getCharge(menu.getBlock());
        for (int i = 10; i < 17; i++) {
            Double n = number(menu.getItemInSlot(i));
            if (n == null) continue;
            int next = charge + n.intValue();
            if (next <= 0 || next > MAX || next == charge) continue;
            ChargableBlock.setCharge(menu.getBlock(), next);
            consume(menu, i);
            return;
        }
    }

    void particles(BlockMenu menu) {
        String raw = BlockStorage.getLocationInfo(menu.getLocation(), "momo-particle");
        int wait = raw == null ? 5 : Integer.parseInt(raw);
        if (--wait <= 0) {
            int n = ChargableBlock.getCharge(menu.getBlock());
            boolean prime = n > 1;
            for (int i = 2; i * i <= n && prime; i++) if (n % i == 0) prime = false;
            if (!put(menu, Advanced.OUTPUT_ROW, a.item(prime ? "PROTON" : "ZYGOTE"), 1)) return;
            if (n > 1) ChargableBlock.setCharge(menu.getBlock(), roll(n + 1));
            wait = 1 + roll(50);
        }
        BlockStorage.addBlockInfo(menu.getBlock(), "momo-particle", Integer.toString(wait), false);
    }

    private static final String[] SINGLE = {"UNCONTROLLABLE_EMPTY_", "FINAL_STAR", "TOKEN_1", "TOKEN_2", "TOKEN_3", "RESOURCE"};
    private static final String[] PRODUCTS = {"CREATIVE_II", "FINAL_ITEM", "COMMAND_BLOCK1", "COMMAND_BLOCK2", "COMMAND_BLOCK3", "FINAL_RULE"};

    void quantify(BlockMenu menu) {
        if (!empty(menu.getItemInSlot(49))) return;
        boolean full = true;
        for (int i = 0; i < 45; i++) {
            ItemStack s = menu.getItemInSlot(i);
            if (empty(s)) return;
            if (s.getAmount() != 64) full = false;
        }
        String product = null;
        if (!full) {
            // Build 9 consumes the complete tray on a failed lottery too.
            if (roll(2001) == 0) product = "QUANTITY_ITEM";
        } else {
            int bits = 0;
            int single = -1;
            for (int i = 0; i < 45; i++) {
                if (i == 0) for (int j = 0; j < SINGLE.length; j++) if (a.is(menu, 0, SINGLE[j])) single = j;
                if (single >= 0) {
                    if (!a.is(menu, i, SINGLE[single])) return;
                } else if (a.is(menu, i, "CREATIVE")) bits |= 64;
                else if (a.is(menu, i, "CREATIVE_I")) bits |= 128;
                else {
                    int j = 0;
                    while (j < BUG.length && !a.is(menu, i, BUG[j])) j++;
                    if (j == BUG.length) return;
                    bits |= 1 << j;
                }
            }
            if (single >= 0) {
                if (single != 0 || roll(2) == 0) product = PRODUCTS[single];
            } else if (bits == 63) product = "BUG_CRYSTAL";
            else if (bits == 192) product = "CREATIVE__";
            else return;
        }
        if (product != null && !put(menu, new int[]{49}, a.item(product), 1)) return;
        for (int i = 0; i < 45; i++) menu.replaceExistingItem(i, null);
    }
}
