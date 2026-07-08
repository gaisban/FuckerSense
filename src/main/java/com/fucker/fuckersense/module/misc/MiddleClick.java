package com.fucker.fuckersense.module.misc;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

public class MiddleClick extends Module {

    private final Setting<String> action = new Setting<>("Action", "Middle click action", "Pearl", new String[]{"Pearl", "Friend", "Block", "Gapple"});

    private boolean wasPressed = false;

    public MiddleClick() {
        super("MiddleClick", "Actions on middle click", Category.MISC);
        addSetting(action);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (mc.player == null) return;

        boolean pressed = mc.options.pickItemKey.isPressed();
        if (pressed && !wasPressed) {
            switch (action.getValue()) {
                case "Pearl" -> throwItem(Items.ENDER_PEARL);
                case "Gapple" -> throwItem(Items.GOLDEN_APPLE);
                case "Block" -> {
                    // Place block
                }
                case "Friend" -> {
                    // Add friend
                }
            }
        }
        wasPressed = pressed;
    }

    private void throwItem(net.minecraft.item.Item item) {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == item) {
                int oldSlot = mc.player.getInventory().selectedSlot;
                mc.player.getInventory().selectedSlot = i;
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                mc.player.getInventory().selectedSlot = oldSlot;
                break;
            }
        }
    }
}
