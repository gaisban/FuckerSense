package com.fucker.fuckersense.module.world;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class Tower extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Tower mode", "Vanilla", new String[]{"Vanilla", "NCP", "Motion", "布吉岛"});
    private final Setting<Boolean> autoBlock = new Setting<>("AutoBlock", "Auto select blocks", true);
    private final Setting<Boolean> swing = new Setting<>("Swing", "Swing animation", true);

    public Tower() {
        super("Tower", "Quickly builds upward", Category.WORLD);
        addSetting(mode);
        addSetting(autoBlock);
        addSetting(swing);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        if (autoBlock.getValue()) {
            int slot = findBlockSlot();
            if (slot == -1) return;
            mc.player.getInventory().selectedSlot = slot;
        }

        BlockPos pos = mc.player.getBlockPos().down();

        if (mc.world.getBlockState(pos).isAir()) {
            placeBlock(pos);
        }

        switch (mode.getValue()) {
            case "Vanilla" -> {
                if (mc.player.isOnGround()) mc.player.jump();
            }
            case "NCP" -> {
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                    mc.player.setVelocity(mc.player.getVelocity().x, 0.42, mc.player.getVelocity().z);
                }
            }
            case "Motion" -> {
                mc.player.setVelocity(mc.player.getVelocity().x, 0.42, mc.player.getVelocity().z);
            }
            case "布吉岛" -> {
                if (mc.player.isOnGround()) mc.player.jump();
                mc.player.setVelocity(mc.player.getVelocity().x, 0.3, mc.player.getVelocity().z);
            }
        }
    }

    private void placeBlock(BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = pos.offset(dir);
            if (!mc.world.getBlockState(neighbor).isAir()) {
                Vec3d hitVec = Vec3d.ofCenter(neighbor).add(Vec3d.of(dir.getVector()).multiply(0.5));
                BlockHitResult hitResult = new BlockHitResult(hitVec, dir.getOpposite(), neighbor, false);
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);
                if (swing.getValue()) mc.player.swingHand(Hand.MAIN_HAND);
                return;
            }
        }
    }

    private int findBlockSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof BlockItem && stack.getCount() > 0) return i;
        }
        return -1;
    }
}
