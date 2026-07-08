package com.fucker.fuckersense.module.player;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;

public class AutoArmor extends Module {

    private final Setting<Boolean> delay = new Setting<>("Delay", "Equip delay", true);
    private final Setting<Integer> minDurability = new Setting<>("MinDurability", "Min durability %", 5, 0, 50);

    public AutoArmor() {
        super("AutoArmor", "Auto equip best armor", Category.PLAYER, -1);
        addSetting(delay);
        addSetting(minDurability);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;

        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack current = mc.player.getEquippedStack(slot);
            int bestSlot = -1;
            float bestScore = getArmorScore(current);

            for (int i = 0; i < 36; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (stack.getItem() instanceof ArmorItem armor) {
                    // 1.21.4: getType() -> getSlotType() or check EquipmentSlot
                    if (armor.getSlotType() == slot) {
                        float score = getArmorScore(stack);
                        if (score > bestScore) {
                            bestScore = score;
                            bestSlot = i;
                        }
                    }
                }
            }

            if (bestSlot != -1) {
                // Equip armor
                mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, bestSlot, 0, net.minecraft.screen.slot.SlotActionType.QUICK_MOVE, mc.player);
            }
        }
    }

    private float getArmorScore(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        float score = 0;

        if (stack.getItem() instanceof ArmorItem armor) {
            // 1.21.4: getProtection() removed, use attribute modifiers or material
            score += armor.getMaterial().getProtectionAmount() * 10;
            score += EnchantmentHelper.getProtectionAmount(mc.world, mc.player, null) * 2;
        }

        float durability = (float) (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage() * 100;
        if (durability < minDurability.getValue()) {
            score = 0;
        }

        return score;
    }
}