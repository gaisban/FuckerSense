package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventRender3D;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.awt.*;

public class Nametags extends Module {

    private final Setting<Boolean> armor = new Setting<>("Armor", "Show armor", true);
    private final Setting<Boolean> health = new Setting<>("Health", "Show health", true);
    private final Setting<Boolean> distance = new Setting<>("Distance", "Show distance", true);
    private final Setting<Boolean> ping = new Setting<>("Ping", "Show ping", true);
    private final Setting<Float> scale = new Setting<>("Scale", "Nametag scale", 1.0f, 0.5f, 2.0f);
    private final Setting<Boolean> background = new Setting<>("Background", "Show background", true);
    private final Setting<Boolean> rounded = new Setting<>("Rounded", "Rounded corners", true);

    public Nametags() {
        super("Nametags", "Custom nametags above players", Category.RENDER);
        addSetting(armor);
        addSetting(health);
        addSetting(distance);
        addSetting(ping);
        addSetting(scale);
        addSetting(background);
        addSetting(rounded);
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        if (mc.world == null) return;

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof PlayerEntity player)) continue;
            if (entity == mc.player) continue;
            if (!entity.isAlive()) continue;

            Vec3d pos = entity.getPos().add(0, entity.getHeight() + 0.5, 0);
            double dist = mc.player.distanceTo(entity);

            if (dist > 64) continue;

            RenderUtil.drawNametag(event.getMatrices(), player, pos, scale.getValue(), 
                    armor.getValue(), health.getValue(), distance.getValue(), 
                    ping.getValue(), background.getValue(), rounded.getValue());
        }
    }
}
