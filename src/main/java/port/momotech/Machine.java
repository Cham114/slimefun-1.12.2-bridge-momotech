package port.momotech;

import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.utils.InventoryUtils;
import java.util.Arrays;
import java.util.function.Consumer;
import me.mrCookieSlime.CSCoreLibPlugin.CSCoreLib;
import me.mrCookieSlime.CSCoreLibPlugin.Configuration.Config;
import me.mrCookieSlime.CSCoreLibPlugin.general.Inventory.ChestMenu;
import me.mrCookieSlime.CSCoreLibPlugin.general.Inventory.ClickAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import me.mrCookieSlime.Slimefun.Misc.compatibles.ProtectionUtils;
import me.mrCookieSlime.Slimefun.Objects.SlimefunBlockHandler;
import me.mrCookieSlime.Slimefun.Objects.SlimefunItem.UnregisterReason;
import me.mrCookieSlime.Slimefun.Objects.handlers.BlockTicker;
import me.mrCookieSlime.Slimefun.api.BlockStorage;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset;
import me.mrCookieSlime.Slimefun.api.item_transport.ItemTransportFlow;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/** One preset per machine; storage and scheduling belong to Slimefun. */
final class Machine {
    private Machine() {}

    static int[] slots(int start, int end) {
        int[] slots = new int[end - start];
        for (int i = 0; i < slots.length; i++) slots[i] = start + i;
        return slots;
    }

    static void install(MomoTech plugin, SlimefunItem machine, int menuSize, int[] inputs,
                        int[] outputs, String hint, Consumer<BlockMenu> process) {
        if (process != null) machine.addItemHandler(new BlockTicker() {
            @Override public boolean isSynchronized() { return true; }
            @Override public void tick(Block b, SlimefunItem item, Config data) {
                if (!plugin.isEnabled() || !machine.getId().equals(BlockStorage.checkID(b))) return;
                BlockMenu menu = BlockStorage.getInventory(b);
                if (menu != null) process.accept(menu);
            }
        });
        machine.register(plugin);
        if (machine.isDisabled()) return;
        String title = machine.getItemName();
        new BlockMenuPreset(machine.getId(), title.substring(0, Math.min(32, title.length()))) {
            @Override public void init() {
                setSize(menuSize);
                ItemStack pane = new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) 9);
                ItemMeta meta = pane.getItemMeta();
                meta.setDisplayName("§b" + hint);
                pane.setItemMeta(meta);
                for (int i = 0; i < menuSize; i++) {
                    if (Arrays.binarySearch(inputs, i) >= 0) continue;
                    if (Arrays.binarySearch(outputs, i) >= 0) {
                        addMenuClickHandler(i, new ChestMenu.AdvancedMenuClickHandler() {
                            @Override public boolean onClick(Player p, int slot, ItemStack item, ClickAction action) { return false; }
                            @Override public boolean onClick(InventoryClickEvent event, Player p, int slot, ItemStack item, ClickAction action) {
                                return event.getHotbarButton() < 0 && empty(event.getCursor());
                            }
                        });
                    } else {
                        addItem(i, pane.clone());
                        addMenuClickHandler(i, (p, slot, cursor, action) -> false);
                    }
                }
            }
            @Override public void newInstance(BlockMenu menu, Block block) {
                // The old preset sizes its clone by temporarily clearing the final slot.
                if (getPresetSlots().contains(menuSize - 1)) {
                    menu.replaceExistingItem(menuSize - 1, getItemInSlot(menuSize - 1).clone());
                }
            }
            @Override public boolean canOpen(Block block, Player p) {
                return p.hasPermission("slimefun.inventory.bypass") || (machine.canUse(p, false)
                    && CSCoreLib.getLib().getProtectionManager().canAccessChest(p.getUniqueId(), block, true)
                    && ProtectionUtils.canAccessItem(p, block));
            }
            @Override public int[] getSlotsAccessedByItemTransport(ItemTransportFlow flow) {
                return (flow == ItemTransportFlow.INSERT ? inputs : outputs).clone();
            }
        };
        // The legacy hook runs for explosions as well as player breaks. Do not drop twice.
        me.mrCookieSlime.Slimefun.Objects.SlimefunItem.SlimefunItem.registerBlockHandler(machine.getId(), new SlimefunBlockHandler() {
            @Override public void onPlace(Player p, Block b, me.mrCookieSlime.Slimefun.Objects.SlimefunItem.SlimefunItem item) {}
            @Override public boolean onBreak(Player p, Block b, me.mrCookieSlime.Slimefun.Objects.SlimefunItem.SlimefunItem item, UnregisterReason reason) {
                BlockMenu menu = BlockStorage.getInventory(b);
                if (menu != null) {
                    menu.close();
                    for (int slot : menu.getPreset().getInventorySlots()) {
                        ItemStack stack = menu.getItemInSlot(slot);
                        if (empty(stack)) continue;
                        b.getWorld().dropItemNaturally(b.getLocation(), stack.clone());
                        menu.replaceExistingItem(slot, null);
                    }
                }
                return true;
            }
        });
    }

    static boolean empty(ItemStack s) {
        return s == null || s.getType() == Material.AIR || s.getAmount() <= 0;
    }

    static void consume(BlockMenu menu, int slot) {
        ItemStack old = menu.getItemInSlot(slot);
        ItemStack next = old.clone();
        next.setAmount(old.getAmount() - 1);
        menu.replaceExistingItem(slot, empty(next) ? null : next);
    }

    // All-or-nothing: never charge an input for an output that cannot fit.
    // Existing equal stacks are filled first, then empty output slots, so generators
    // no longer leave many half-empty stacks (for example 8 per slot).
    static boolean put(BlockMenu menu, int[] outputs, ItemStack result, int count) {
        if (result == null || count <= 0) return false;
        ItemStack copy = result.clone();
        copy.setAmount(count);
        return InventoryUtils.push(menu, outputs, copy);
    }

    static void puzzle(BlockMenu menu, ItemStack none, ItemStack alpha, ItemStack beta) {
        int count = none != null ? 9 : 27;
        int out = count + 4;
        if (!empty(menu.getItemInSlot(out)) && count == 9) return;
        ItemStack[] rows = new ItemStack[count];
        for (int i = 0; i < count; i++) {
            rows[i] = menu.getItemInSlot(i);
            if (empty(rows[i])) return;
        }
        boolean ascending = rows[0].getAmount() < rows[1].getAmount();
        for (int i = 1; i < count; i++) {
            if (count == 9) {
                for (int j = 0; j < i; j++) {
                    if (rows[i].getAmount() == rows[j].getAmount() || rows[i].isSimilar(rows[j])) return;
                }
            } else if (i % 9 != 0) {
                int delta = rows[i].getAmount() - rows[i - 1].getAmount();
                if (ascending ? delta <= 0 : delta >= 0) return;
            }
        }
        if (put(menu, new int[] {out}, none != null ? none : ascending ? beta : alpha, 1)) {
            for (int i = 0; i < count; i++) menu.replaceExistingItem(i, null);
        }
    }
}
