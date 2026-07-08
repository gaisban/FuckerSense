package com.fucker.fuckersense.module.world;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.Timer;
import net.minecraft.block.BlockState;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class EggAura extends Module {

    private final Setting<Float> range = new Setting<>("Range", "Break range", 5.0f, 1.0f, 6.0f);
    private final Setting<Integer> delay = new Setting<>("Delay", "Break delay", 100, 0, 500);
    private final Setting<Boolean> swing = new Setting<>("Swing", "Swing animation", true);

    private final Timer timer = new Timer();

    public EggAura() {
        super("EggAura", "Automatically breaks eggs in SkyWars", Category.WORLD);
        addSetting(range);
        addSetting(delay);
        addSetting(swing);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (mc.player == null || mc.world == null) return;
        if (!timer.hasTimePassed(delay.getValue())) return;

        BlockPos egg = findEgg();
        if (egg == null) return;

        mc.interactionManager.attackBlock(egg, Direction.UP);
        if (swing.getValue()) mc.player.swingHand(Hand.MAIN_HAND);

        timer.reset();
    }

    private BlockPos findEgg() {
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
                    if (state.getBlock().toString().contains("egg") && dist < closestDist) {
                        closestDist = dist;
                        closest = pos;
                    }
                }
            }
        }

        return closest;
    }
}
