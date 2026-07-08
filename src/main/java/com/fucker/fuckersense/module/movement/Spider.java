package com.fucker.fuckersense.module.movement;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class Spider extends Module {

    private final Setting<Float> speed = new Setting<>("Speed", "Climb speed", 0.2f, 0.1f, 1.0f);

    public Spider() {
        super("Spider", "Climb walls like a spider", Category.MOVEMENT);
        addSetting(speed);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (mc.player.horizontalCollision) {
            mc.player.setVelocity(mc.player.getVelocity().x, speed.getValue(), mc.player.getVelocity().z);
        }
    }
}
