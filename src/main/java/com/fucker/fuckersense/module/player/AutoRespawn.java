package com.fucker.fuckersense.module.player;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;

public class AutoRespawn extends Module {
    public AutoRespawn() {
        super("AutoRespawn", "Automatically respawns on death", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (mc.player != null && mc.player.isDead()) {
            mc.player.requestRespawn();
        }
    }
}
