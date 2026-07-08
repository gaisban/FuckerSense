package com.fucker.fuckersense.mixin;

import com.fucker.fuckersense.FuckerSense;
import com.fucker.fuckersense.event.EventKey;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardMixin {

    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void onKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        if (FuckerSense.INSTANCE != null && window == MinecraftClient.getInstance().getWindow().getHandle()) {
            if (action == 1 || action == 2) {
                FuckerSense.INSTANCE.getModuleManager().getModules().forEach(module -> {
                    if (module.getKeyBind() == key) {
                        module.toggle();
                    }
                });

                EventKey event = new EventKey(key, action);
                FuckerSense.INSTANCE.getEventManager().post(event);
                if (event.isCancelled()) {
                    ci.cancel();
                }
            }
        }
    }
}