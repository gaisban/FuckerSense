package com.fucker.fuckersense.module.player;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class Regen extends Module {

    private final Setting<Integer> health = new Setting<>("Health", "Regen when below", 18, 1, 20);
    private final Setting<Integer> packets = new Setting<>("Packets", "Packets per tick", 20, 1, 100);
    private final Setting<String> mode = new Setting<>("Mode", "Regen mode", "Packet", new String[]{"Packet", "Vanilla", "布吉岛"});

    public Regen() {
        super("Regen", "Faster health regeneration", Category.PLAYER);
        addSetting(mode);
        addSetting(health);
        addSetting(packets);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (mc.player == null) return;
        if (mc.player.getHealth() >= health.getValue()) return;
        if (!mc.player.getHungerManager().isNotFull()) return;

        if (mode.getValue().equals("Packet")) {
            for (int i = 0; i < packets.getValue(); i++) {
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(mc.player.isOnGround(), false));
            }
        } else if (mode.getValue().equals("布吉岛")) {
            for (int i = 0; i < 5; i++) {
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, false));
            }
        }
    }
}
