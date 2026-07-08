package com.fucker.fuckersense.mixin;

import com.fucker.fuckersense.FuckerSense;
import com.fucker.fuckersense.module.movement.NoSlow;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {

    @Inject(method = "getMovementSpeed", at = @At("RETURN"), cancellable = true)
    private void onGetMovementSpeed(CallbackInfoReturnable<Float> cir) {
        if (FuckerSense.INSTANCE != null) {
            NoSlow noSlow = (NoSlow) FuckerSense.INSTANCE.getModuleManager().getModule("NoSlow");
            if (noSlow != null && noSlow.shouldNoSlow() && ((PlayerEntity)(Object)this).isUsingItem()) {
                cir.setReturnValue(cir.getReturnValue() * 5.0f);
            }
        }
    }
}
