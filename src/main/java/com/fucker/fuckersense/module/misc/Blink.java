package com.fucker.fuckersense.module.misc;

import com.fucker.fuckersense.event.EventPacket;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

import java.util.ArrayList;
import java.util.List;

public class Blink extends Module {

    private final Setting<Boolean> pulse = new Setting<>("Pulse", "Auto pulse mode", false);
    private final Setting<Integer> pulseDelay = new Setting<>("PulseDelay", "Pulse delay", 500, 100, 5000);

    private final List<Packet<?>> packets = new ArrayList<>();

    public Blink() {
        super("Blink", "Cancels movement packets", Category.MISC);
        addSetting(pulse);
        addSetting(pulseDelay);
    }

    @EventTarget
    public void onPacket(EventPacket event) {
        if (!event.isOutgoing()) return;
        if (event.getPacket() instanceof PlayerMoveC2SPacket) {
            packets.add(event.getPacket());
            event.cancel();
        }
    }

    @Override
    public void onDisable() {
        for (Packet<?> packet : packets) {
            mc.getNetworkHandler().sendPacket(packet);
        }
        packets.clear();
    }

    public void pulse() {
        for (Packet<?> packet : packets) {
            mc.getNetworkHandler().sendPacket(packet);
        }
        packets.clear();
    }
}
