package com.fucker.fuckersense.module.player;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MiningToolItem;

public class AutoTool extends Module {

    private final Setting<Boolean> switchBack = new Setting<>("SwitchBack", "Switch back to previous slot", true);
    private final Setting<Boolean> silent = new Setting<>("Silent", "Silent switch", false);
    private final Setting<Boolean> requireSneak = new Setting<>("RequireSneak", "Only when sneaking", false);

    private int oldSlot = -1;

    public AutoTool() {
        super("AutoTool", "Automatically selects best tool", Category.PLAYER);
        addSetting(switchBack);
        addSetting(silent);
        addSetting(requireSneak);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (mc.player == null || mc.world == null) return;
        if (requireSneak.getValue() && !mc.player.isSneaking()) return;
        if (mc.crosshairTarget == null) return;

        if (mc.crosshairTarget.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
            BlockState state = mc.world.getBlockState(((net.minecraft.util.hit.BlockHitResult) mc.crosshairTarget).getBlockPos());

            int bestSlot = -1;
            float bestSpeed = 1.0f;

            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                float speed = stack.getMiningSpeedMultiplier(state);

                if (speed > bestSpeed) {
                    bestSpeed = speed;
                    bestSlot = i;
                }
            }

            if (bestSlot != -1 && bestSlot != mc.player.getInventory().selectedSlot) {
                if (oldSlot == -1) oldSlot = mc.player.getInventory().selectedSlot;
                mc.player.getInventory().selectedSlot = bestSlot;
            }
        } else {
            if (switchBack.getValue() && oldSlot != -1) {
                mc.player.getInventory().selectedSlot = oldSlot;
                oldSlot = -1;
            }
        }
    }

    @Override
    public void onDisable() {
        if (switchBack.getValue() && oldSlot != -1) {
            mc.player.getInventory().selectedSlot = oldSlot;
            oldSlot = -1;
        }
    }
}
