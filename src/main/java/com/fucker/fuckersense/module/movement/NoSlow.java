package com.fucker.fuckersense.module.movement;

import com.fucker.fuckersense.event.EventPacket;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.item.BowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.SwordItem;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class NoSlow extends Module {

    private final Setting<Boolean> items = new Setting<>("Items", "No slow items", true);
    private final Setting<Boolean> blocks = new Setting<>("Blocks", "No slow blocks", true);
    private final Setting<Boolean> swords = new Setting<>("Swords", "No slow swords", true);
    private final Setting<Boolean> bow = new Setting<>("Bow", "No slow bow", true);

    public NoSlow() {
        super("NoSlow", "Remove item slowdown", Category.MOVEMENT, -1);
        addSetting(items);
        addSetting(blocks);
        addSetting(swords);
        addSetting(bow);
    }

    @Override
    public void onTick() {
        if (mc.player != null && mc.interactionManager != null) {
            ItemStack stack = mc.player.getMainHandStack();
            Item item = stack.getItem();

            boolean shouldNoSlow = false;

            if (items.getValue()) {
                // 1.21.4: Check if item is food using Item.isFood() or FoodComponent
                // FoodComponent class may not exist, use item.getFoodComponent() or isFood()
                if (item.getComponents().contains(net.minecraft.component.DataComponentTypes.FOOD)) {
                    shouldNoSlow = true;
                }
            }

            if (bow.getValue() && item instanceof BowItem) {
                shouldNoSlow = true;
            }

            if (swords.getValue() && item instanceof SwordItem) {
                shouldNoSlow = true;
            }

            if (blocks.getValue() && item instanceof ShieldItem) {
                shouldNoSlow = true;
            }

            if (shouldNoSlow && mc.player.isUsingItem()) {
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                    mc.player.getYaw(), mc.player.getPitch(), mc.player.isOnGround(), false));
            }
        }
    }
}