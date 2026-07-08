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

public class Fucker extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Fucker mode", "Bed", new String[]{"Bed", "Egg", "Cake", "Beacon", "All"});
    private final Setting<Float> range = new Setting<>("Range", "Break range", 5.0f, 1.0f, 6.0f);
    private final Setting<Integer> delay = new Setting<>("Delay", "Break delay", 100, 0, 1000);
    private final Setting<Boolean> throughWalls = new Setting<>("ThroughWalls", "Break through walls", false);
    private final Setting<Boolean> swing = new Setting<>("Swing", "Swing animation", true);

    private final Timer timer = new Timer();

    public Fucker() {
        super("Fucker", "Breaks beds/eggs in BedWars", Category.WORLD);
        addSetting(mode);
        addSetting(range);
        addSetting(delay);
        addSetting(throughWalls);
        addSetting(swing);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (mc.player == null || mc.world == null) return;
        if (!timer.hasTimePassed(delay.getValue())) return;

        BlockPos target = findTarget();
        if (target == null) return;

        mc.interactionManager.attackBlock(target, Direction.UP);
        mc.player.swingHand(Hand.MAIN_HAND);

        timer.reset();
    }

    private BlockPos findTarget() {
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
                    boolean isTarget = false;

                    switch (mode.getValue()) {
                        case "Bed" -> isTarget = state.getBlock() instanceof BedBlock;
                        case "Egg" -> isTarget = state.getBlock().toString().contains("egg");
                        case "Cake" -> isTarget = state.getBlock().toString().contains("cake");
                        case "Beacon" -> isTarget = state.getBlock().toString().contains("beacon");
                        case "All" -> isTarget = state.getBlock() instanceof BedBlock || 
                                              state.getBlock().toString().contains("egg") ||
                                              state.getBlock().toString().contains("cake") ||
                                              state.getBlock().toString().contains("beacon");
                    }

                    if (isTarget && dist < closestDist) {
                        closestDist = dist;
                        closest = pos;
                    }
                }
            }
        }

        return closest;
    }
}
