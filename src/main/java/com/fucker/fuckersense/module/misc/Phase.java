package com.fucker.fuckersense.module.misc;

import com.fucker.fuckersense.event.EventMotion;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class Phase extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Phase mode", "Vanilla", new String[]{"Vanilla", "NCP", "布吉岛"});

    public Phase() {
        super("Phase", "Walk through blocks", Category.MISC);
        addSetting(mode);
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (!event.isPre()) return;

        if (mc.player != null && mc.options.sneakKey.isPressed()) {
            mc.player.noClip = true;
            mc.player.setVelocity(mc.player.getVelocity().x, 0, mc.player.getVelocity().z);
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null) mc.player.noClip = false;
    }
}
