package com.fucker.fuckersense.module.movement;

import com.fucker.fuckersense.event.EventMotion;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class LongJump extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Long jump mode", "NCP", new String[]{"NCP", "Vanilla", "布吉岛"});
    private final Setting<Float> boost = new Setting<>("Boost", "Jump boost", 2.0f, 1.0f, 5.0f);

    private boolean jumped = false;

    public LongJump() {
        super("LongJump", "Jump further distances", Category.MOVEMENT);
        addSetting(mode);
        addSetting(boost);
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (!event.isPre()) return;

        if (mc.player.isOnGround() && mc.options.jumpKey.isPressed() && !jumped) {
            mc.player.jump();
            double yaw = Math.toRadians(mc.player.getYaw());
            mc.player.setVelocity(-Math.sin(yaw) * boost.getValue(), mc.player.getVelocity().y, Math.cos(yaw) * boost.getValue());
            jumped = true;
        }

        if (mc.player.isOnGround()) {
            jumped = false;
        }
    }
}
