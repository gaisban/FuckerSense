package com.fucker.fuckersense.module.world;

import com.fucker.fuckersense.event.EventPacket;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;

public class SpeedMine extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Speed mine mode", "Vanilla", new String[]{"Vanilla", "Packet", "Insta", "布吉岛"});
    private final Setting<Float> speed = new Setting<>("Speed", "Mine speed multiplier", 1.5f, 1.0f, 3.0f);

    public SpeedMine() {
        super("SpeedMine", "Mines blocks faster", Category.WORLD);
        addSetting(mode);
        addSetting(speed);
    }

    @EventTarget
    public void onPacket(EventPacket event) {
        if (!event.isOutgoing()) return;

        if (event.getPacket() instanceof PlayerActionC2SPacket packet) {
            if (packet.getAction() == PlayerActionC2SPacket.Action.START_DESTROY_BLOCK) {
                if (mode.getValue().equals("Packet")) {
                    mc.interactionManager.attackBlock(packet.getPos(), packet.getDirection());
                }
            }
        }
    }

    public float getSpeedMultiplier() {
        return isEnabled() ? speed.getValue() : 1.0f;
    }
}
