package com.fucker.fuckersense.module.world;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

public class AutoPlace extends Module {

    private final Setting<Float> range = new Setting<>("Range", "Place range", 4.0f, 1.0f, 6.0f);
    private final Setting<Boolean> swing = new Setting<>("Swing", "Swing animation", true);
    private final Setting<Boolean> requireSneak = new Setting<>("RequireSneak", "Only when sneaking", false);

    public AutoPlace() {
        super("AutoPlace", "Automatically places blocks you look at", Category.WORLD);
        addSetting(range);
        addSetting(swing);
        addSetting(requireSneak);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (mc.player == null || mc.crosshairTarget == null) return;
        if (requireSneak.getValue() && !mc.player.isSneaking()) return;
        if (!(mc.player.getMainHandStack().getItem() instanceof BlockItem)) return;
        if (mc.crosshairTarget.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) return;

        BlockHitResult hitResult = (BlockHitResult) mc.crosshairTarget;
        BlockPos pos = hitResult.getBlockPos().offset(hitResult.getSide());

        if (mc.player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > range.getValue() * range.getValue()) return;

        if (mc.world.getBlockState(pos).isAir()) {
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);
            if (swing.getValue()) mc.player.swingHand(Hand.MAIN_HAND);
        }
    }
}
