package com.fucker.fuckersense.mixin;

import com.fucker.fuckersense.FuckerSense;
import com.fucker.fuckersense.module.render.Hitboxes;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {

    @Inject(method = "getBoundingBox", at = @At("RETURN"), cancellable = true)
    private void onGetBoundingBox(CallbackInfoReturnable<Box> cir) {
        if (FuckerSense.INSTANCE != null) {
            Hitboxes hitboxes = (Hitboxes) FuckerSense.INSTANCE.getModuleManager().getModule("Hitboxes");
            if (hitboxes != null && hitboxes.isEnabled()) {
                Box box = cir.getReturnValue();
                float expansion = hitboxes.getExpansion();
                cir.setReturnValue(box.expand(expansion));
            }
        }
    }
}
