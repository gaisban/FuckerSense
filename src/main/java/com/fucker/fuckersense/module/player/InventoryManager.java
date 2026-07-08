package com.fucker.fuckersense.module.player;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class InventoryManager extends Module {

    private final Setting<Boolean> dropGarbage = new Setting<>("DropGarbage", "Drop garbage items", true);
    private final Setting<Boolean> sort = new Setting<>("Sort", "Auto sort items", true);

    public InventoryManager() {
        super("InventoryManager", "Manage inventory", Category.PLAYER, -1);
        addSetting(dropGarbage);
        addSetting(sort);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.currentScreen != null) return;

        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;

            if (dropGarbage.getValue() && isGarbage(stack)) {
                mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, i, 1, SlotActionType.THROW, mc.player);
            }
        }
    }

    private boolean isGarbage(ItemStack stack) {
        Item item = stack.getItem();
        // 1.21.4: Check by item type instead of specific classes
        // Poisonous potato, rotten flesh, spider eye, pufferfish are all Items.XXX
        if (item == Items.POISONOUS_POTATO || item == Items.ROTTEN_FLESH || 
            item == Items.SPIDER_EYE || item == Items.PUFFERFISH) {
            return true;
        }
        // Check for broken tools
        if (stack.isDamageable() && stack.getDamage() >= stack.getMaxDamage() - 1) {
            return true;
        }
        return false;
    }
}