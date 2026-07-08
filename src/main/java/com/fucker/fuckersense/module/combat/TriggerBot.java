package com.fucker.fuckersense.module.combat;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.Timer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

public class TriggerBot extends Module {

    private final Setting<Integer> aps = new Setting<>("APS", "Attacks per second", 12, 1, 20);
    private final Setting<Boolean> players = new Setting<>("Players", "Attack players", true);
    private final Setting<Boolean> animals = new Setting<>("Animals", "Attack animals", false);
    private final Setting<Boolean> mobs = new Setting<>("Mobs", "Attack mobs", true);

    private final Timer timer = new Timer();

    public TriggerBot() {
        super("TriggerBot", "Attacks when looking at entities", Category.COMBAT);
        addSetting(aps);
        addSetting(players);
        addSetting(animals);
        addSetting(mobs);
    }

    @EventTarget
    public void onTick(EventTick event) {
        if (mc.crosshairTarget instanceof EntityHitResult hitResult) {
            Entity entity = hitResult.getEntity();

            if (!entity.isAlive()) return;
            if (entity == mc.player) return;

            if (entity instanceof PlayerEntity && !players.getValue()) return;
            if (entity instanceof net.minecraft.entity.passive.AnimalEntity && !animals.getValue()) return;
            if (entity instanceof net.minecraft.entity.mob.HostileEntity && !mobs.getValue()) return;

            if (timer.hasTimePassed(1000 / aps.getValue())) {
                mc.interactionManager.attackEntity(mc.player, entity);
                mc.player.swingHand(Hand.MAIN_HAND);
                timer.reset();
            }
        }
    }
}
