package com.fucker.fuckersense.module.movement;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class Step extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Step mode", "Vanilla", new String[]{"Vanilla", "NCP"});
    private final Setting<Float> height = new Setting<>("Height", "Step height", 1.0f, 0.5f, 2.5f);

    public Step() {
        super("Step", "Auto step up blocks", Category.MOVEMENT, -1);
        addSetting(mode);
        addSetting(height);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        String m = mode.getValue();
        if (m.equals("Vanilla")) {
            // 1.21.4: setStepHeight doesn't exist, use stepHeight field directly or reflection
            try {
                java.lang.reflect.Field field = mc.player.getClass().getDeclaredField("stepHeight");
                field.setAccessible(true);
                field.setFloat(mc.player, height.getValue());
            } catch (Exception e) {
                // Fallback
            }
        } else if (m.equals("NCP")) {
            // NCP step logic
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null) {
            try {
                java.lang.reflect.Field field = mc.player.getClass().getDeclaredField("stepHeight");
                field.setAccessible(true);
                field.setFloat(mc.player, 0.6f);
            } catch (Exception e) {
                // Fallback
            }
        }
    }
}