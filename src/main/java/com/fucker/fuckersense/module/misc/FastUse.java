package com.fucker.fuckersense.module.misc;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class FastUse extends Module {

    private final Setting<Integer> speed = new Setting<>("Speed", "Use speed", 0, 0, 4);

    public FastUse() {
        super("FastUse", "Uses items faster", Category.MISC);
        addSetting(speed);
    }

    @Override
    public void onTick() {
        if (mc.player != null && mc.options.useKey.isPressed()) {
            mc.itemUseCooldown = speed.getValue();
        }
    }
}
