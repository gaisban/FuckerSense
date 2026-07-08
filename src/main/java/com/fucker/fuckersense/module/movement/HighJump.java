package com.fucker.fuckersense.module.movement;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class HighJump extends Module {

    private final Setting<Float> motion = new Setting<>("Motion", "Jump motion", 0.8f, 0.42f, 2.0f);

    public HighJump() {
        super("HighJump", "Jump higher", Category.MOVEMENT);
        addSetting(motion);
    }

    @Override
    public void onTick() {
        if (mc.player != null && mc.player.isOnGround() && mc.options.jumpKey.isPressed()) {
            mc.player.setVelocity(mc.player.getVelocity().x, motion.getValue(), mc.player.getVelocity().z);
        }
    }
}
