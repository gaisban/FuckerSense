package com.fucker.fuckersense.module.player;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.Timer;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

public class ChestStealer extends Module {

    private final Setting<Integer> delay = new Setting<>("Delay", "Steal delay", 100, 0, 500);
    private final Setting<Boolean> smart = new Setting<>("Smart", "Only steal useful items", true);
    private final Setting<Boolean> close = new Setting<>("AutoClose", "Close chest when empty", true);
    private final Setting<Boolean> checkTitle = new Setting<>("CheckTitle", "Check chest title", false);

    private final Timer timer = new Timer();

    public ChestStealer() {
        super("ChestStealer", "Automatically steals from chests", Category.PLAYER);
        addSetting(delay);
        addSetting(smart);
        addSetting(close);
        addSetting(checkTitle);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (!(mc.currentScreen instanceof GenericContainerScreen screen)) return;
        if (!timer.hasTimePassed(delay.getValue())) return;

        boolean empty = true;

        for (int i = 0; i < screen.getScreenHandler().getInventory().size(); i++) {
            ItemStack stack = screen.getScreenHandler().getInventory().getStack(i);
            if (!stack.isEmpty()) {
                if (!smart.getValue() || isUseful(stack)) {
                    mc.interactionManager.clickSlot(screen.getScreenHandler().syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                    timer.reset();
                    empty = false;
                    return;
                }
            }
        }

        if (empty && close.getValue()) {
            mc.player.closeHandledScreen();
        }
    }

    private boolean isUseful(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String name = stack.getItem().toString().toLowerCase();
        return name.contains("sword") || name.contains("pickaxe") || name.contains("axe") ||
               name.contains("armor") || name.contains("food") || name.contains("golden") ||
               name.contains("diamond") || name.contains("iron") || name.contains("emerald") ||
               name.contains("pearl") || name.contains("block") || name.contains("potion");
    }
}
