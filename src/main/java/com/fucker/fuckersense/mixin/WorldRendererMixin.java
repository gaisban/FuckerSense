package com.fucker.fuckersense.mixin;

import com.fucker.fuckersense.FuckerSense;
import com.fucker.fuckersense.event.EventRender3D;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(MatrixStack matrices, RenderTickCounter tickCounter, boolean renderBlockOutline,
                          Camera camera, GameRenderer gameRenderer,
                          Matrix4f positionMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
        if (FuckerSense.INSTANCE != null) {
            float tickDelta = tickCounter.getTickDelta(false);
            FuckerSense.INSTANCE.getEventManager().post(new EventRender3D(matrices, camera, tickDelta, positionMatrix, projectionMatrix));
        }
    }
}