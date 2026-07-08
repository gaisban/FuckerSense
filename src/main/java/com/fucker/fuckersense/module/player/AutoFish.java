package com.fucker.fuckersense.module.player;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.Timer;
import net.minecraft.item.FishingRodItem;
import net.minecraft.util.Hand;

public class AutoFish extends Module {

    private final Setting<Integer> recastDelay = new Setting<>("RecastDelay", "Delay before recasting", 1000, 500, 5000);

    private final Timer timer = new Timer();
    private boolean casted = false;
    private int ticksSinceSplash = 0;

    public AutoFish() {
        super("AutoFish", "Automatically fishes", Category.PLAYER);
        addSetting(recastDelay);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (mc.player == null || mc.player.fishHook == null) {
            casted = false;
            return;
        }

        if (mc.player.getMainHandStack().getItem() instanceof FishingRodItem) {
            if (!casted) {
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                casted = true;
                timer.reset();
            }

            // Check if fish is biting (hook moves)
            if (mc.player.fishHook.isOnGround() || mc.player.fishHook.getHookedEntity() != null) {
                if (timer.hasTimePassed(500)) {
                    mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                    casted = false;
                    timer.reset();
                }
            }
        }
    }
}
