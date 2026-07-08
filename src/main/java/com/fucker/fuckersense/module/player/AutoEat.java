package com.fucker.fuckersense.module.player;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

public class AutoEat extends Module {

    private final Setting<Integer> hunger = new Setting<>("Hunger", "Min hunger level", 15, 1, 20);
    private final Setting<Boolean> gapple = new Setting<>("Gapple", "Eat golden apples", true);

    public AutoEat() {
        super("AutoEat", "Auto eat food", Category.PLAYER, -1);
        addSetting(hunger);
        addSetting(gapple);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;

        if (mc.player.getHungerManager().getFoodLevel() <= hunger.getValue() && !mc.player.isUsingItem()) {
            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                // 1.21.4: Use DataComponentTypes.FOOD instead of getFoodComponent()
                if (stack.getComponents().contains(net.minecraft.component.DataComponentTypes.FOOD)) {
                    mc.player.getInventory().selectedSlot = i;
                    mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                    break;
                }
            }
        }
    }
}