package com.fucker.fuckersense.module.world;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.Timer;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.ArrayList;
import java.util.List;

public class Nuker extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Nuker mode", "Normal", new String[]{"Normal", "Flat", "Smash", "布吉岛"});
    private final Setting<Float> range = new Setting<>("Range", "Break range", 4.0f, 1.0f, 6.0f);
    private final Setting<Integer> delay = new Setting<>("Delay", "Break delay", 0, 0, 500);
    private final Setting<Boolean> autoTool = new Setting<>("AutoTool", "Auto select tool", true);
    private final Setting<Boolean> swing = new Setting<>("Swing", "Swing animation", true);
    private final Setting<Boolean> rayTrace = new Setting<>("RayTrace", "Check line of sight", true);

    private final Timer timer = new Timer();
    private List<BlockPos> blocks = new ArrayList<>();

    public Nuker() {
        super("Nuker", "Breaks multiple blocks at once", Category.WORLD);
        addSetting(mode);
        addSetting(range);
        addSetting(delay);
        addSetting(autoTool);
        addSetting(swing);
        addSetting(rayTrace);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (mc.player == null || mc.world == null) return;
        if (!timer.hasTimePassed(delay.getValue())) return;

        blocks.clear();

        int r = (int) Math.ceil(range.getValue());
        BlockPos playerPos = mc.player.getBlockPos();

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    if (mc.player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= range.getValue() * range.getValue()) {
                        BlockState state = mc.world.getBlockState(pos);
                        if (!state.isAir() && state.getHardness(mc.world, pos) >= 0) {
                            if (mode.getValue().equals("Flat") && pos.getY() != playerPos.getY()) continue;
                            blocks.add(pos);
                        }
                    }
                }
            }
        }

        for (BlockPos pos : blocks) {
            mc.interactionManager.updateBlockBreakingProgress(pos, Direction.UP);
            if (swing.getValue()) mc.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
        }

        timer.reset();
    }
}
