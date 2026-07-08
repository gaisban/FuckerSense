package com.fucker.fuckersense.module.movement;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class Sprint extends Module {

    private final Setting<Boolean> allDirections = new Setting<>("AllDirections", "Sprint in all directions", true);
    private final Setting<Boolean> checkGround = new Setting<>("CheckGround", "Only sprint on ground", false);

    public Sprint() {
        super("Sprint", "Automatically sprints", Category.MOVEMENT);
        addSetting(allDirections);
        addSetting(checkGround);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (mc.player == null) return;
        if (mc.player.getHungerManager().getFoodLevel() <= 6) return;
        if (mc.player.isSneaking()) return;
        if (checkGround.getValue() && !mc.player.isOnGround()) return;

        if (allDirections.getValue()) {
            if (mc.player.input.movementForward != 0 || mc.player.input.movementSideways != 0) {
                mc.player.setSprinting(true);
            }
        } else {
            if (mc.player.input.movementForward > 0) {
                mc.player.setSprinting(true);
            }
        }
    }
}
