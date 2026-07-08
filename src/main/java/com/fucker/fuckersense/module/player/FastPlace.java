package com.fucker.fuckersense.module.player;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class FastPlace extends Module {

    private final Setting<Integer> speed = new Setting<>("Speed", "Place speed", 0, 0, 4);

    public FastPlace() {
        super("FastPlace", "Fast block place", Category.PLAYER, -1);
        addSetting(speed);
    }

    @Override
    public void onTick() {
        if (mc.player != null && mc.interactionManager != null) {
            try {
                java.lang.reflect.Field field = mc.getClass().getDeclaredField("itemUseCooldown");
                field.setAccessible(true);
                field.set(mc, speed.getValue());
            } catch (Exception e) {
                // Fallback
            }
        }
    }
}