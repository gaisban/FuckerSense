package com.fucker.fuckersense.mixin;

import com.fucker.fuckersense.FuckerSense;
import com.fucker.fuckersense.event.EventPacket;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConnection.class)
public class ClientConnectionMixin {

    @Inject(method = "handlePacket", at = @At("HEAD"), cancellable = true)
    private static void onHandlePacket(Packet<?> packet, ClientConnection connection, CallbackInfo ci) {
        if (FuckerSense.INSTANCE != null) {
            EventPacket event = new EventPacket(packet, false);
            FuckerSense.INSTANCE.getEventManager().post(event);
            if (event.isCancelled()) {
                ci.cancel();
            }
        }
    }
}
