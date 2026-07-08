package com.fucker.fuckersense.module.misc;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.Timer;

public class Spammer extends Module {

    private final Setting<String> message = new Setting<>("Message", "Spam message", "FuckerSense on top!");
    private final Setting<Integer> delay = new Setting<>("Delay", "Spam delay ms", 1000, 100, 10000);
    private final Setting<Boolean> random = new Setting<>("Random", "Add random suffix", false);
    private final Setting<Integer> maxLength = new Setting<>("MaxLength", "Max message length", 256, 1, 256);

    private final Timer timer = new Timer();

    public Spammer() {
        super("Spammer", "Spams chat messages", Category.MISC);
        addSetting(message);
        addSetting(delay);
        addSetting(random);
        addSetting(maxLength);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (!timer.hasTimePassed(delay.getValue())) return;

        String msg = message.getValue();
        if (random.getValue()) {
            msg += " " + (int) (Math.random() * 10000);
        }

        if (msg.length() > maxLength.getValue()) {
            msg = msg.substring(0, maxLength.getValue());
        }

        if (mc.player != null && mc.getNetworkHandler() != null) {
            mc.player.networkHandler.sendChatMessage(msg);
        }

        timer.reset();
    }
}
