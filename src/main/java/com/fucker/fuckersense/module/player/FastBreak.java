package com.fucker.fuckersense.module.player;

import com.fucker.fuckersense.event.EventPacket;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;

public class FastBreak extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Fast break mode", "Vanilla", new String[]{"Vanilla", "Packet", "布吉岛"});
    private final Setting<Float> speed = new Setting<>("Speed", "Break speed multiplier", 1.5f, 1.0f, 3.0f);

    public FastBreak() {
        super("FastBreak", "Breaks blocks faster", Category.PLAYER);
        addSetting(mode);
        addSetting(speed);
    }

    @EventTarget
    public void onPacket(EventPacket event) {
        if (!event.isOutgoing()) return;

        if (event.getPacket() instanceof PlayerActionC2SPacket packet) {
            if (packet.getAction() == PlayerActionC2SPacket.Action.START_DESTROY_BLOCK && mode.getValue().equals("Packet")) {
                mc.interactionManager.attackBlock(packet.getPos(), packet.getDirection());
            }
        }
    }

    @Override
    public void onTick() {
        if (mode.getValue().equals("Vanilla")) {
            // Vanilla fast break handled by mixin
        }
    }
}
