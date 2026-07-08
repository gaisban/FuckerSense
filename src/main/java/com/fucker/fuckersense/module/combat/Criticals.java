package com.fucker.fuckersense.module.combat;

import com.fucker.fuckersense.event.EventAttack;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.Timer;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class Criticals extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Critical hit mode", "Packet", new String[]{"Packet", "Jump", "MiniJump", "布吉岛"});
    private final Setting<Integer> delay = new Setting<>("Delay", "Delay between criticals", 0, 0, 500);

    private final Timer timer = new Timer();

    public Criticals() {
        super("Criticals", "Always deal critical hits", Category.COMBAT);
        addSetting(mode);
        addSetting(delay);
    }

    @EventTarget
    public void onAttack(EventAttack event) {
        if (!mc.player.isOnGround()) return;
        if (mc.player.isTouchingWater() || mc.player.isInLava()) return;
        if (!timer.hasTimePassed(delay.getValue())) return;

        switch (mode.getValue()) {
            case "Packet" -> {
                double x = mc.player.getX();
                double y = mc.player.getY();
                double z = mc.player.getZ();
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 0.0625, z, false, false));
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, false));
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 1.1E-5, z, false, false));
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, false));
            }
            case "Jump" -> mc.player.jump();
            case "MiniJump" -> mc.player.addVelocity(0, 0.1, 0);
            case "布吉岛" -> {
                // 布吉岛 safe criticals
                double x = mc.player.getX();
                double y = mc.player.getY();
                double z = mc.player.getZ();
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 0.05, z, false, false));
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, false));
            }
        }

        timer.reset();
    }
}
