package com.fucker.fuckersense.module.player;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

public class Zoot extends Module {

    public Zoot() {
        super("Zoot", "Auto drink milk", Category.PLAYER, -1);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;

        if (mc.player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.POISON) ||
            mc.player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.WITHER)) {
            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                // 1.21.4: Use Items.MILK_BUCKET instead of MilkBucketItem class
                if (stack.getItem() == Items.MILK_BUCKET) {
                    mc.player.getInventory().selectedSlot = i;
                    mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                    break;
                }
            }
        }
    }
}