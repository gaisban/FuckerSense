package com.fucker.fuckersense.module.movement;

import com.fucker.fuckersense.event.EventMotion;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class Fly extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Fly mode", "Vanilla", new String[]{"Vanilla", "Creative", "Packet", "Jetpack", "布吉岛", "Heypixel"});
    private final Setting<Float> speed = new Setting<>("Speed", "Fly speed", 0.5f, 0.1f, 5.0f);
    private final Setting<Boolean> antiKick = new Setting<>("AntiKick", "Prevent kick for flying", true);

    private int tickCounter = 0;

    public Fly() {
        super("Fly", "Allows you to fly", Category.MOVEMENT);
        addSetting(mode);
        addSetting(speed);
        addSetting(antiKick);
    }

    @EventTarget
    public void onMotion(EventMotion event) {
        if (!event.isPre()) return;

        switch (mode.getValue()) {
            case "Vanilla" -> {
                mc.player.getAbilities().flying = true;
                mc.player.getAbilities().setFlySpeed(speed.getValue());

                if (mc.options.jumpKey.isPressed()) mc.player.setVelocity(mc.player.getVelocity().x, speed.getValue(), mc.player.getVelocity().z);
                else if (mc.options.sneakKey.isPressed()) mc.player.setVelocity(mc.player.getVelocity().x, -speed.getValue(), mc.player.getVelocity().z);
                else mc.player.setVelocity(mc.player.getVelocity().x, 0, mc.player.getVelocity().z);
            }
            case "Creative" -> {
                mc.player.getAbilities().allowFlying = true;
                mc.player.getAbilities().flying = true;
            }
            case "Packet" -> {
                double x = mc.player.getX();
                double y = mc.player.getY();
                double z = mc.player.getZ();

                if (mc.options.jumpKey.isPressed()) y += speed.getValue();
                else if (mc.options.sneakKey.isPressed()) y -= speed.getValue();

                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, false));
                mc.player.setPos(x, y, z);
            }
            case "Jetpack" -> {
                if (mc.options.jumpKey.isPressed()) {
                    mc.player.setVelocity(mc.player.getVelocity().x, speed.getValue(), mc.player.getVelocity().z);
                }
            }
            case "布吉岛" -> {
                // 布吉岛 fly bypass - very limited
                if (tickCounter++ % 20 == 0 && antiKick.getValue()) {
                    mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                            mc.player.getX(), mc.player.getY() - 0.1, mc.player.getZ(), true, false));
                }
                mc.player.setVelocity(0, mc.player.getVelocity().y * 0.6, 0);
                if (mc.options.jumpKey.isPressed()) mc.player.setVelocity(mc.player.getVelocity().x, 0.1, mc.player.getVelocity().z);
            }
            case "Heypixel" -> {
                // Heypixel fly - almost vanilla but slower
                mc.player.getAbilities().flying = true;
                mc.player.getAbilities().setFlySpeed(0.05f);
            }
        }
    }

    @Override
    public void onDisable() {
        mc.player.getAbilities().flying = false;
        mc.player.getAbilities().allowFlying = false;
        tickCounter = 0;
    }
}
