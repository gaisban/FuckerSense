package com.fucker.fuckersense.module.player;

import com.fucker.fuckersense.event.EventPacket;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class NoFall extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "NoFall mode", "Packet", new String[]{"Packet", "Spoof", "MLG", "布吉岛"});
    private final Setting<Integer> distance = new Setting<>("Distance", "Minimum fall distance", 3, 1, 10);

    public NoFall() {
        super("NoFall", "Prevents fall damage", Category.PLAYER);
        addSetting(mode);
        addSetting(distance);
    }

    @EventTarget
    public void onPacket(EventPacket event) {
        if (!event.isOutgoing()) return;

        if (event.getPacket() instanceof PlayerMoveC2SPacket packet) {
            if (mc.player.fallDistance > distance.getValue()) {
                switch (mode.getValue()) {
                    case "Packet" -> {
                        mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, false));
                        mc.player.fallDistance = 0;
                    }
                    case "Spoof" -> {
                        // Modify packet to show on ground
                        mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                                mc.player.getX(), mc.player.getY(), mc.player.getZ(), true, false));
                        event.cancel();
                    }
                    case "MLG" -> {
                        // Place water bucket
                        if (mc.player.getInventory().contains(Items.WATER_BUCKET.getDefaultStack())) {
                            // MLG logic would go here
                        }
                    }
                    case "布吉岛" -> {
                        // 布吉岛 safe nofall - minimal packets
                        if (mc.player.fallDistance > 3) {
                            mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, false));
                        }
                    }
                }
            }
        }
    }
}
