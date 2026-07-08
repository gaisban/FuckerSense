package com.fucker.fuckersense.module.world;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.Timer;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class ChestAura extends Module {

    private final Setting<Float> range = new Setting<>("Range", "Open range", 4.0f, 1.0f, 6.0f);
    private final Setting<Integer> delay = new Setting<>("Delay", "Open delay", 200, 0, 1000);
    private final Setting<Boolean> enderChest = new Setting<>("EnderChest", "Open ender chests", true);
    private final Setting<Boolean> shulker = new Setting<>("Shulker", "Open shulker boxes", true);
    private final Setting<Boolean> rotate = new Setting<>("Rotate", "Rotate to chest", true);
    private final Setting<Boolean> close = new Setting<>("AutoClose", "Close after stealing", true);
    private final Setting<String> serverMode = new Setting<>("Server", "Server mode", "Vanilla", new String[]{"Vanilla", "布吉岛"});

    private final Timer timer = new Timer();
    private BlockPos lastChest = null;

    public ChestAura() {
        super("ChestAura", "Automatically opens nearby chests", Category.WORLD);
        addSetting(range);
        addSetting(delay);
        addSetting(enderChest);
        addSetting(shulker);
        addSetting(rotate);
        addSetting(close);
        addSetting(serverMode);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (mc.player == null || mc.world == null) return;
        if (mc.currentScreen != null) return;
        if (!timer.hasTimePassed(delay.getValue())) return;

        BlockPos chest = findChest();
        if (chest == null || chest.equals(lastChest)) return;

        if (rotate.getValue()) {
            Vec3d chestVec = Vec3d.ofCenter(chest);
            double diffX = chestVec.x - mc.player.getX();
            double diffY = chestVec.y - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
            double diffZ = chestVec.z - mc.player.getZ();
            double dist = Math.sqrt(diffX * diffX + diffZ * diffZ);
            float yaw = (float) (Math.atan2(diffZ, diffX) * 180.0 / Math.PI) - 90.0f;
            float pitch = (float) (-(Math.atan2(diffY, dist) * 180.0 / Math.PI));
            mc.player.setYaw(yaw);
            mc.player.setPitch(pitch);
        }

        Vec3d hitVec = Vec3d.ofCenter(chest);
        BlockHitResult hitResult = new BlockHitResult(hitVec, Direction.UP, chest, false);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);

        lastChest = chest;
        timer.reset();
    }

    private BlockPos findChest() {
        int r = (int) Math.ceil(range.getValue());
        BlockPos playerPos = mc.player.getBlockPos();
        BlockPos closest = null;
        double closestDist = Double.MAX_VALUE;

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    double dist = mc.player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                    if (dist > range.getValue() * range.getValue()) continue;

                    BlockState state = mc.world.getBlockState(pos);
                    boolean isChest = state.getBlock() instanceof ChestBlock;
                    boolean isEnder = enderChest.getValue() && state.getBlock() instanceof EnderChestBlock;
                    boolean isShulker = shulker.getValue() && state.getBlock() instanceof ShulkerBoxBlock;

                    if ((isChest || isEnder || isShulker) && dist < closestDist) {
                        closestDist = dist;
                        closest = pos;
                    }
                }
            }
        }

        return closest;
    }
}
