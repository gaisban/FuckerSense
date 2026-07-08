package com.fucker.fuckersense.module.combat;

import com.fucker.fuckersense.event.EventAttack;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.RotationUtil;
import com.fucker.fuckersense.util.Timer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class KillAura extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Attack mode", "Single", new String[]{"Single", "Switch", "Multi"});
    private final Setting<Double> range = new Setting<>("Range", "Attack range", 4.0, 1.0, 6.0);
    private final Setting<Double> wallRange = new Setting<>("WallRange", "Through walls", 3.0, 0.0, 6.0);
    private final Setting<Integer> aps = new Setting<>("APS", "Attacks per second", 12, 1, 20);
    private final Setting<Boolean> rotation = new Setting<>("Rotation", "Auto rotate", true);
    private final Setting<Boolean> silent = new Setting<>("Silent", "Silent rotation", true);
    private final Setting<Boolean> players = new Setting<>("Players", "Attack players", true);
    private final Setting<Boolean> animals = new Setting<>("Animals", "Attack animals", false);
    private final Setting<Boolean> monsters = new Setting<>("Monsters", "Attack monsters", true);
    private final Setting<Boolean> invisible = new Setting<>("Invisible", "Attack invisible", true);
    private final Setting<Boolean> dead = new Setting<>("Dead", "Attack dead entities", false);
    private final Setting<Boolean> teammates = new Setting<>("Team", "Attack teammates", false);
    private final Setting<Boolean> raytrace = new Setting<>("RayTrace", "Check line of sight", true);
    private final Setting<String> sort = new Setting<>("Sort", "Target priority", "Distance", new String[]{"Distance", "Health", "Angle"});
    private final Setting<Boolean> autoBlock = new Setting<>("AutoBlock", "Block with sword", true);
    private final Setting<String> blockMode = new Setting<>("BlockMode", "Blocking mode", "Vanilla", new String[]{"Vanilla", "Packet", "Fake"});

    private final Timer attackTimer = new Timer();
    private Entity target = null;
    private List<Entity> targets = new ArrayList<>();
    private int targetIndex = 0;
    private boolean blocking = false;

    public KillAura() {
        super("KillAura", "Automatically attacks entities", Category.COMBAT, -1);
        addSetting(mode);
        addSetting(range);
        addSetting(wallRange);
        addSetting(aps);
        addSetting(rotation);
        addSetting(silent);
        addSetting(players);
        addSetting(animals);
        addSetting(monsters);
        addSetting(invisible);
        addSetting(dead);
        addSetting(teammates);
        addSetting(raytrace);
        addSetting(sort);
        addSetting(autoBlock);
        addSetting(blockMode);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        if (target != null && !isValidTarget(target)) {
            target = null;
        }

        targets.clear();
        for (Entity entity : mc.world.getEntities()) {
            if (isValidTarget(entity)) {
                targets.add(entity);
            }
        }

        if (targets.isEmpty()) {
            stopBlocking();
            return;
        }

        sortTargets();

        String m = mode.getValue();
        if (m.equals("Single")) {
            target = targets.get(0);
        } else if (m.equals("Switch")) {
            if (target == null || !targets.contains(target)) {
                target = targets.get(targetIndex % targets.size());
                targetIndex++;
            }
        } else if (m.equals("Multi")) {
            target = targets.get(0);
        }

        if (target == null) {
            stopBlocking();
            return;
        }

        if (rotation.getValue()) {
            rotateTo(target);
        }

        int delay = 1000 / aps.getValue();
        if (attackTimer.hasTimeElapsed(delay)) {
            if (m.equals("Multi")) {
                for (Entity t : targets.subList(0, Math.min(3, targets.size()))) {
                    attackEntity(t);
                }
            } else {
                attackEntity(target);
            }
            attackTimer.reset();
        }

        if (autoBlock.getValue() && mc.player.getMainHandStack().getItem() instanceof net.minecraft.item.SwordItem) {
            startBlocking();
        } else {
            stopBlocking();
        }
    }

    private boolean isValidTarget(Entity entity) {
        if (entity == null) return false;
        if (entity == mc.player) return false;
        if (mc.player.squaredDistanceTo(entity) > range.getValue() * range.getValue()) return false;

        if (!(entity instanceof LivingEntity living)) return false;

        if (!living.isAlive()) {
            if (!dead.getValue()) return false;
        } else {
            if (living.getHealth() <= 0) return false;
        }

        if (living.isDead()) return false;

        if (!invisible.getValue() && living.isInvisible()) return false;

        if (entity instanceof PlayerEntity player) {
            if (!players.getValue()) return false;
            if (player == mc.player) return false;
            if (player.getUuid().equals(mc.player.getUuid())) return false;
            if (player.isSpectator()) return false;
            if (!teammates.getValue() && mc.player.isTeammate(player)) return false;
        } else if (entity instanceof HostileEntity) {
            if (!monsters.getValue()) return false;
        } else if (entity instanceof PassiveEntity) {
            if (!animals.getValue()) return false;
        } else {
            return false;
        }

        if (raytrace.getValue() && !mc.player.canSee(entity)) {
            if (mc.player.squaredDistanceTo(entity) > wallRange.getValue() * wallRange.getValue()) {
                return false;
            }
        }

        return true;
    }

    private void sortTargets() {
        String s = sort.getValue();
        Vec3d playerPos = mc.player.getPos();

        targets.sort((a, b) -> {
            switch (s) {
                case "Health":
                    float ha = a instanceof LivingEntity ? ((LivingEntity)a).getHealth() : 100;
                    float hb = b instanceof LivingEntity ? ((LivingEntity)b).getHealth() : 100;
                    return Float.compare(ha, hb);
                case "Angle":
                    double aa = getAngleTo(a);
                    double ab = getAngleTo(b);
                    return Double.compare(aa, ab);
                case "Distance":
                default:
                    double da = mc.player.squaredDistanceTo(a);
                    double db = mc.player.squaredDistanceTo(b);
                    return Double.compare(da, db);
            }
        });
    }

    private double getAngleTo(Entity entity) {
        Vec3d targetPos = entity.getPos().add(0, entity.getHeight() / 2, 0);
        float[] rot = RotationUtil.getRotationTo(targetPos);
        float yawDiff = Math.abs(MathHelper.wrapDegrees(rot[0] - mc.player.getYaw()));
        float pitchDiff = Math.abs(rot[1] - mc.player.getPitch());
        return yawDiff + pitchDiff;
    }

    private void rotateTo(Entity entity) {
        Vec3d targetPos = entity.getPos().add(0, entity.getHeight() / 2, 0);
        float[] rot = RotationUtil.getRotationTo(targetPos);

        if (silent.getValue()) {
            mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                rot[0], MathHelper.clamp(rot[1], -90, 90, false), mc.player.isOnGround()));
        } else {
            mc.player.setYaw(rot[0]);
            mc.player.setPitch(rot[1]);
        }
    }

    private void attackEntity(Entity entity) {
        if (entity == null) return;
        if (!entity.isAlive() || entity.isRemoved()) return;

        mc.interactionManager.attackEntity(mc.player, entity);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private void startBlocking() {
        if (!blocking) {
            String bm = blockMode.getValue();
            if (bm.equals("Vanilla")) {
                mc.options.useKey.setPressed(true);
            } else if (bm.equals("Packet")) {
                mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(Hand.OFF_HAND));
            }
            blocking = true;
        }
    }

    private void stopBlocking() {
        if (blocking) {
            String bm = blockMode.getValue();
            if (bm.equals("Vanilla")) {
                mc.options.useKey.setPressed(false);
            }
            blocking = false;
        }
    }

    @Override
    public void onDisable() {
        stopBlocking();
        target = null;
        targets.clear();
    }
}