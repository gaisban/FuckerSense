package com.fucker.fuckersense.module.player;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class FastUse extends Module {

    private final Setting<Integer> speed = new Setting<>("Speed", "Use speed", 0, 0, 4);

    public FastUse() {
        super("FastUse", "Fast item use", Category.PLAYER, -1);
        addSetting(speed);
    }

    @Override
    public void onTick() {
        if (mc.player != null && mc.interactionManager != null) {
            // 1.21.4: itemUseCooldown is private, use accessor or reflection
            // Simplified: just set the interaction manager's field via reflection
            try {
                java.lang.reflect.Field field = mc.getClass().getDeclaredField("itemUseCooldown");
                field.setAccessible(true);
                field.set(mc, speed.getValue());
            } catch (Exception e) {
                // Fallback: do nothing if reflection fails
            }
        }
    }
}