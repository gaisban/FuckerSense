package com.fucker.fuckersense.module.world;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.Timer;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class BedAura extends Module {

    private final Setting<Float> range = new Setting<>("Range", "Break range", 5.0f, 1.0f, 6.0f);
    private final Setting<Integer> delay = new Setting<>("Delay", "Break delay", 100, 0, 500);
    private final Setting<Boolean> ownBed = new Setting<>("OwnBed", "Break own bed too", false);
    private final Setting<Boolean> throughWalls = new Setting<>("ThroughWalls", "Break through walls", true);
    private final Setting<String> serverMode = new Setting<>("Server", "Server mode", "Vanilla", new String[]{"Vanilla", "布吉岛"});

    private final Timer timer = new Timer();

    public BedAura() {
        super("BedAura", "Automatically breaks enemy beds", Category.WORLD);
        addSetting(range);
        addSetting(delay);
        addSetting(ownBed);
        addSetting(throughWalls);
        addSetting(serverMode);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (mc.player == null || mc.world == null) return;
        if (!timer.hasTimePassed(delay.getValue())) return;

        BlockPos bed = findBed();
        if (bed == null) return;

        mc.interactionManager.attackBlock(bed, Direction.UP);
        mc.player.swingHand(Hand.MAIN_HAND);

        timer.reset();
    }

    private BlockPos findBed() {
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
                    if (state.getBlock() instanceof BedBlock && dist < closestDist) {
                        closestDist = dist;
                        closest = pos;
                    }
                }
            }
        }

        return closest;
    }
}
