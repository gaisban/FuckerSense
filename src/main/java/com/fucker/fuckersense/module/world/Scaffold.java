package com.fucker.fuckersense.module.world;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.RotationUtil;
import com.fucker.fuckersense.util.Timer;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Scaffold extends Module {

    private final Setting<String> mode = new Setting<>("Mode", "Scaffold mode", "Normal", new String[]{"Normal", "Telly", "Legit"});
    private final Setting<Boolean> swing = new Setting<>("Swing", "Swing animation", true);
    private final Setting<Boolean> keepY = new Setting<>("KeepY", "Keep same Y level", false);
    private final Setting<Boolean> rotation = new Setting<>("Rotation", "Rotate to block", true);

    private BlockPos lastPlacePos = null;
    private Timer timer = new Timer();
    private int placedBlocks = 0;
    private boolean wasOnGround = false;

    public Scaffold() {
        super("Scaffold", "Automatically places blocks under you", Category.WORLD, -1);
        addSetting(mode);
        addSetting(swing);
        addSetting(keepY);
        addSetting(rotation);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        String m = mode.getValue();
        if (m.equals("Telly")) {
            doTellyScaffold();
        } else if (m.equals("Legit")) {
            doLegitScaffold();
        } else {
            doNormalScaffold();
        }
    }

    private void doTellyScaffold() {
        boolean onGround = mc.player.isOnGround();

        if (!onGround && wasOnGround) {
            BlockPos pos = getPlacePos();
            if (pos != null && isValidPlacePos(pos)) {
                placeBlock(pos, true);
            }
        } else if (onGround && !wasOnGround) {
            placedBlocks = 0;
        }

        wasOnGround = onGround;

        if (mc.player.getVelocity().y < -0.3 && mc.player.fallDistance > 0.5) {
            BlockPos pos = getPlacePos();
            if (pos != null && isValidPlacePos(pos)) {
                placeBlock(pos, false);
            }
        }
    }

    private void doNormalScaffold() {
        BlockPos pos = getPlacePos();
        if (pos == null) return;

        if (!isValidPlacePos(pos)) {
            for (Direction dir : Direction.values()) {
                if (dir == Direction.UP) continue;
                BlockPos extended = pos.offset(dir);
                if (isValidPlacePos(extended)) {
                    placeBlock(extended, false);
                    break;
                }
            }
            return;
        }
        placeBlock(pos, false);
    }

    private void doLegitScaffold() {
        if (!timer.hasTimeElapsed(80)) return;
        BlockPos pos = getPlacePos();
        if (pos != null && isValidPlacePos(pos)) {
            placeBlock(pos, false);
            timer.reset();
        }
    }

    private BlockPos getPlacePos() {
        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();

        if (keepY.getValue()) {
            y = Math.floor(y);
        }

        BlockPos pos = BlockPos.ofFloored(x, y - 0.5, z);

        if (!mc.world.getBlockState(pos).isAir()) {
            return null;
        }

        return pos;
    }

    private boolean isValidPlacePos(BlockPos pos) {
        if (pos == null) return false;

        BlockState state = mc.world.getBlockState(pos);
        if (!state.isAir() && !state.isReplaceable()) return false;

        for (Direction dir : Direction.values()) {
            BlockPos neighbor = pos.offset(dir);
            BlockState neighborState = mc.world.getBlockState(neighbor);
            if (!neighborState.isAir() && neighborState.isSolidBlock(mc.world, neighbor)) {
                return true;
            }
        }
        return false;
    }

    private void placeBlock(BlockPos pos, boolean silent) {
        Direction bestFace = null;
        BlockPos bestNeighbor = null;
        double bestScore = -1;

        for (Direction dir : Direction.values()) {
            BlockPos neighbor = pos.offset(dir);
            BlockState neighborState = mc.world.getBlockState(neighbor);

            if (neighborState.isAir() || !neighborState.isSolidBlock(mc.world, neighbor)) continue;

            double score = 0;
            Vec3d playerPos = mc.player.getEyePos();
            Vec3d faceCenter = Vec3d.ofCenter(neighbor).add(Vec3d.of(dir.getVector()).multiply(0.5));
            double dist = playerPos.squaredDistanceTo(faceCenter);
            score = 1000 - dist;

            if (score > bestScore) {
                bestScore = score;
                bestFace = dir;
                bestNeighbor = neighbor;
            }
        }

        if (bestFace == null || bestNeighbor == null) return;

        int blockSlot = findBlockSlot();
        if (blockSlot == -1) return;

        int oldSlot = mc.player.getInventory().selectedSlot;

        Vec3d hitVec = Vec3d.ofCenter(bestNeighbor).add(
            Vec3d.of(bestFace.getVector()).multiply(0.5 + Math.random() * 0.1 - 0.05));

        if (rotation.getValue()) {
            float[] rot = RotationUtil.getRotationTo(hitVec);
            if (silent) {
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                    rot[0], MathHelper.clamp(rot[1], -90, 90), mc.player.isOnGround()));
            } else {
                mc.player.setYaw(rot[0]);
                mc.player.setPitch(rot[1]);
            }
        }

        mc.player.getInventory().selectedSlot = blockSlot;

        BlockHitResult hitResult = new BlockHitResult(hitVec, bestFace, bestNeighbor, false);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);

        if (swing.getValue()) {
            mc.player.networkHandler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
        }

        if (!silent) {
            mc.player.getInventory().selectedSlot = oldSlot;
        } else {
            mc.execute(() -> mc.player.getInventory().selectedSlot = oldSlot);
        }

        placedBlocks++;
        lastPlacePos = pos;
    }

    private int findBlockSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof BlockItem) {
                BlockItem blockItem = (BlockItem) stack.getItem();
                if (blockItem.getBlock() == Blocks.SAND || blockItem.getBlock() == Blocks.GRAVEL) {
                    continue;
                }
                return i;
            }
        }
        return -1;
    }

    @Override
    public void onDisable() {
        placedBlocks = 0;
        lastPlacePos = null;
        wasOnGround = false;
    }
}