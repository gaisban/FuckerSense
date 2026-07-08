package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventRender3D;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

import java.awt.*;

public class BlockOverlay extends Module {

    private final Setting<Color> color = new Setting<>("Color", "Overlay color", new Color(255, 100, 100, 100));
    private final Setting<Boolean> outline = new Setting<>("Outline", "Show outline", true);
    private final Setting<Float> lineWidth = new Setting<>("LineWidth", "Outline width", 2.0f, 0.5f, 5.0f);

    public BlockOverlay() {
        super("BlockOverlay", "Highlights targeted block", Category.RENDER);
        addSetting(color);
        addSetting(outline);
        addSetting(lineWidth);
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        if (mc.crosshairTarget == null || !(mc.crosshairTarget instanceof BlockHitResult hitResult)) return;

        BlockPos pos = hitResult.getBlockPos();
        if (mc.world.getBlockState(pos).isAir()) return;

        RenderUtil.drawBlockFill(event.getMatrices(), pos, color.getValue());
        if (outline.getValue()) {
            RenderUtil.drawBlockOutline(event.getMatrices(), pos, new Color(color.getValue().getRed(), color.getValue().getGreen(), color.getValue().getBlue()), lineWidth.getValue());
        }
    }
}
