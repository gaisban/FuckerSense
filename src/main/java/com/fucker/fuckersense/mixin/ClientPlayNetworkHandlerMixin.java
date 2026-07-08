package com.fucker.fuckersense.mixin;

import com.fucker.fuckersense.FuckerSense;
import com.fucker.fuckersense.event.EventPacket;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    @Inject(method = "sendPacket", at = @At("HEAD"), cancellable = true)
    private void onSendPacket(Packet<?> packet, CallbackInfo ci) {
        if (FuckerSense.INSTANCE != null) {
            EventPacket event = new EventPacket(packet, true);
            FuckerSense.INSTANCE.getEventManager().post(event);
            if (event.isCancelled()) {
                ci.cancel();
            }
        }
    }
}