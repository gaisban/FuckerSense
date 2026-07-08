package com.fucker.fuckersense.module.combat;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.Timer;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public class AutoClicker extends Module {

    private final Setting<Integer> cps = new Setting<>("CPS", "Clicks per second", 10, 1, 20);
    private final Setting<Boolean> rightClick = new Setting<>("RightClick", "Right click mode", false);
    private final Setting<Boolean> blocksOnly = new Setting<>("BlocksOnly", "Only when holding blocks", false);

    private final Timer timer = new Timer();

    public AutoClicker() {
        super("AutoClicker", "Automatically clicks", Category.COMBAT);
        addSetting(cps);
        addSetting(rightClick);
        addSetting(blocksOnly);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (!timer.hasTimePassed(1000 / cps.getValue())) return;

        if (rightClick.getValue()) {
            if (mc.options.useKey.isPressed()) {
                mc.options.useKey.setPressed(false);
                mc.options.useKey.setPressed(true);
            }
        } else {
            if (mc.options.attackKey.isPressed()) {
                mc.options.attackKey.setPressed(false);
                mc.options.attackKey.setPressed(true);
            }
        }

        timer.reset();
    }
}
