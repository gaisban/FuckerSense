package com.fucker.fuckersense.module.misc;

import com.fucker.fuckersense.event.EventPacket;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;

public class Disabler extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Disabler mode", "Vanilla", new String[]{"Vanilla", "Verus", "AAC"});

    public Disabler() {
        super("Disabler", "Disable anti-cheat checks", Category.MISC, -1);
        addSetting(mode);
    }

    public void onPacket(EventPacket event) {
        if (event.isOutgoing()) {
            // 1.21.4: KeepAliveC2SPacket exists
            if (event.getPacket() instanceof KeepAliveC2SPacket) {
                String m = mode.getValue();
                if (m.equals("Vanilla")) {
                    event.setCancelled(true);
                }
            }
        }
    }
}