package com.fucker.fuckersense.module.misc;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class GhostHand extends Module {

    private final Setting<Float> reach = new Setting<>("Reach", "Interaction reach", 6.0f, 3.0f, 10.0f);

    public GhostHand() {
        super("GhostHand", "Interact through walls", Category.MISC);
        addSetting(reach);
    }

    public float getReach() {
        return reach.getValue();
    }
}
