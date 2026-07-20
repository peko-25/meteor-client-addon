package com.peko25.meteoraddon.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.ItemSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class SlotRefiller extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Integer> slot = sgGeneral.add(new IntSetting.Builder()
        .name("slot")
        .description("Inventory slot to monitor (0-8 hotbar, 9-35 main, 40 offhand).")
        .defaultValue(7)
        .range(0, 40)
        .sliderRange(0, 40)
        .build()
    );

    private final Setting<Item> item = sgGeneral.add(new ItemSetting.Builder()
        .name("item")
        .description("Item to refill the slot with.")
        .defaultValue(Items.TOTEM_OF_UNDYING)
        .build()
    );

    private final Setting<Integer> minCount = sgGeneral.add(new IntSetting.Builder()
        .name("min-count")
        .description("Refills when the slot has this many or fewer items, or is empty.")
        .defaultValue(1)
        .range(1, 64)
        .sliderRange(1, 64)
        .build()
    );

    private final Setting<Integer> delay = sgGeneral.add(new IntSetting.Builder()
        .name("delay")
        .description("Ticks between refill operations.")
        .defaultValue(5)
        .range(0, 40)
        .sliderRange(0, 40)
        .build()
    );

    private final Setting<Boolean> searchHotbar = sgGeneral.add(new BoolSetting.Builder()
        .name("search-hotbar")
        .description("Also search the hotbar as a source for refill items.")
        .defaultValue(false)
        .build()
    );

    private int delayLeft;
    private boolean notFoundWarning;

    public SlotRefiller() {
        super(Categories.Player, "slot-refiller", "Refills a configurable slot with a configurable item when it drops below a threshold.");
    }

    @Override
    public void onActivate() {
        delayLeft = 0;
        notFoundWarning = false;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null) return;

        if (delayLeft > 0) {
            delayLeft--;
            return;
        }

        int targetSlot = slot.get();
        Item targetItem = item.get();
        int threshold = minCount.get();

        ItemStack targetStack = mc.player.getInventory().getItem(targetSlot);

        boolean needsRefill;
        if (targetStack.isEmpty()) {
            needsRefill = true;
        } else if (targetStack.getItem() == targetItem) {
            needsRefill = targetStack.getCount() <= threshold;
        } else {
            return;
        }

        if (!needsRefill) {
            notFoundWarning = false;
            return;
        }

        boolean hotbar = searchHotbar.get();
        int searchStart = hotbar ? 0 : 9;
        int searchEnd = 36;
        int sourceSlot = -1;

        for (int i = searchStart; i < searchEnd; i++) {
            if (i == targetSlot) continue;
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem() == targetItem) {
                sourceSlot = i;
                break;
            }
        }

        if (sourceSlot == -1) {
            if (!notFoundWarning) {
                warning("No %s found in inventory", targetItem.getName(ItemStack.EMPTY).getString());
                notFoundWarning = true;
            }
            return;
        }

        notFoundWarning = false;
        InvUtils.move().from(sourceSlot).to(targetSlot);
        delayLeft = delay.get();
    }
}
