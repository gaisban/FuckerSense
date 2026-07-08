package com.fucker.fuckersense.mixin;

import com.fucker.fuckersense.FuckerSense;
import com.fucker.fuckersense.module.combat.Velocity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Inject(method = "takeKnockback", at = @At("HEAD"), cancellable = true)
    private void onTakeKnockback(double strength, double x, double z, CallbackInfo ci) {
        if (FuckerSense.INSTANCE != null) {
            Velocity velocity = (Velocity) FuckerSense.INSTANCE.getModuleManager().getModule("Velocity");
            if (velocity != null && velocity.shouldNoPush()) {
                ci.cancel();
            }
        }
    }
}
