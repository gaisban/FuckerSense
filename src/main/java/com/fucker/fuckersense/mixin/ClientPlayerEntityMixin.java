package com.fucker.fuckersense.mixin;

import com.fucker.fuckersense.FuckerSense;
import com.fucker.fuckersense.event.EventMotion;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {

    @Inject(method = "sendMovementPackets", at = @At("HEAD"), cancellable = true)
    private void onSendMovementPackets(CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;

        EventMotion preEvent = new EventMotion(player.getX(), player.getY(), player.getZ(), 
                player.getYaw(), player.getPitch(), player.isOnGround(), true);

        if (FuckerSense.INSTANCE != null) {
            FuckerSense.INSTANCE.getEventManager().post(preEvent);
            if (preEvent.isCancelled()) {
                ci.cancel();
                return;
            }

            // Apply modified values
            // Note: In real implementation, modify packet values
        }
    }
}
