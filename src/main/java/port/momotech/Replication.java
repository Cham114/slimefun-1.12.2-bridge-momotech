package port.momotech;

import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import java.util.HashSet;
import java.util.Set;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import port.momotech.Advanced.Device;
import static port.momotech.Digital.roll;
import static port.momotech.Machine.*;

final class Replication {
    private static final String LETTERS = "qwertyuiopasdfghjklzxcvbnmQWERTYUIOPASDFGHJKLZXCVBNM123456789_0";
    private static final int[] LETTER_OUT = slots(27,36);
    private static final int[] OUT = {7};
    private final Advanced a;
    private final Set<String> blacklist = new HashSet<>();
    private boolean otherAddons;

    Replication(Advanced a) { this.a = a; }

    Device device(String id) {
        blacklist.addAll(a.plugin.getConfig().getStringList("copier-blacklist"));
        otherAddons = a.plugin.getConfig().getBoolean("allow-external-items", false);
        switch (id) {
            case "ID_PUTTER": return new Device("左放一张ID卡，右放符号，逐字写入",9,new int[]{1,7},new int[0],0,this::write);
            case "ID_CHANGER": return new Device("消耗一张有效ID卡，制造对应物品",9,new int[]{1},OUT,0,this::create);
            case "LETTER_CONSTRUCTOR": return new Device("α、空、β → 随机字符",45,new int[]{10,13,16},LETTER_OUT,0,this::letter);
            case "FINAL_COPIER": return new Device("左投纠缠量子，中放模板，右取副本",9,new int[]{1,4},OUT,0,this::duplicate);
            case "RANDOM_COPIER":
                int[] inputs = slots(0,37);
                inputs[36] = 46;
                return new Device("36格模板种类、数量均不同；γ抽奖10%",54,inputs,new int[]{52},0,this::lottery);
            default: throw new IllegalArgumentException(id);
        }
    }

    private void letter(BlockMenu m) {
        if (!a.is(m,13,"EMPTY_SHELL")) return;
        if (!(a.is(m,10,"CREATIVE") && a.is(m,16,"CREATIVE_I")) && !(a.is(m,16,"CREATIVE") && a.is(m,10,"CREATIVE_I"))) return;
        if (put(m, LETTER_OUT, a.digital.tagged("LETTER", String.valueOf(LETTERS.charAt(roll(LETTERS.length())))), 1)) {
            consume(m,10); consume(m,13); consume(m,16);
        }
    }

    private void write(BlockMenu m) {
        String id = a.digital.value(m.getItemInSlot(1), "ID_CARD");
        if (id == null || !id.matches("ID:[A-Za-z0-9_]{0,63}") || m.getItemInSlot(1).getAmount() != 1) return;
        String ch = a.digital.value(m.getItemInSlot(7), "LETTER");
        if (ch == null || ch.length() != 1 || !LETTERS.contains(ch)) return;
        m.replaceExistingItem(1, a.digital.tagged("ID_CARD", id + ch));
        consume(m, 7);
    }

    private void create(BlockMenu m) {
        if (!empty(m.getItemInSlot(7))) return;
        String card = a.digital.value(m.getItemInSlot(1), "ID_CARD");
        if (card == null || !card.matches("ID:[A-Za-z0-9_]{1,64}")) return;
        SlimefunItem item = SlimefunItem.getById(card.substring(3));
        if (allowed(item) && put(m, OUT, item.getItem(), 1)) consume(m,1);
    }

    private boolean allowed(SlimefunItem entry) {
        if (entry == null || entry.isDisabled() || entry.isHidden() || blacklist.contains(entry.getId())) return false;
        if (!otherAddons && entry.getAddon() != a.plugin) return false;
        return safe(entry.getItem());
    }

    private boolean safe(ItemStack item) {
        String type = item.getType().name();
        return !type.contains("SHULKER_BOX") && !type.startsWith("COMMAND") && !type.equals("BARRIER")
            && !type.startsWith("STRUCTURE_") && !type.equals("BEDROCK") && !(item.getItemMeta() instanceof BlockStateMeta);
    }

    // Return only a pristine template, never player-owned arbitrary NBT or storage contents.
    private ItemStack template(ItemStack item) {
        if (empty(item) || !safe(item)) return null;
        if (!item.hasItemMeta()) return new ItemStack(item.getType(), 1, item.getDurability());
        SlimefunItem entry = SlimefunItem.getByItem(item);
        return allowed(entry) && entry.getItem().isSimilar(item) ? entry.getItem() : null;
    }

    private void duplicate(BlockMenu m) {
        if (!empty(m.getItemInSlot(7)) || !a.is(m,1,"QUANTUM1")) return;
        ItemStack result = template(m.getItemInSlot(4));
        if (result != null && put(m, OUT, result, 1)) consume(m,1);
    }

    private void lottery(BlockMenu m) {
        if (!empty(m.getItemInSlot(52)) || !a.is(m,46,"CREATIVE_II")) return;
        boolean[] counts = new boolean[65];
        Set<ItemStack> seen = new HashSet<>();
        int chosen = roll(36);
        ItemStack result = null;
        for (int i = 0; i < 36; i++) {
            ItemStack raw = m.getItemInSlot(i);
            if (empty(raw) || raw.getAmount() > 64 || counts[raw.getAmount()]) return;
            counts[raw.getAmount()] = true;
            ItemStack sample = template(raw);
            if (sample == null || !seen.add(sample)) return;
            if (chosen == i) result = sample;
        }
        if (roll(10) != 0 || put(m, new int[]{52}, result, 1)) consume(m,46);
    }
}
