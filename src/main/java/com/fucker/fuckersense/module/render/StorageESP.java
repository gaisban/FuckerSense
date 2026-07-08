package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.event.EventRender3D;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.RenderUtil;
import net.minecraft.block.*;
import net.minecraft.util.math.BlockPos;

import java.awt.*;

public class StorageESP extends Module {

    private final Setting<Boolean> chest = new Setting<>("Chest", "Show chests", true);
    private final Setting<Boolean> enderChest = new Setting<>("EnderChest", "Show ender chests", true);
    private final Setting<Boolean> furnace = new Setting<>("Furnace", "Show furnaces", true);
    private final Setting<Boolean> hopper = new Setting<>("Hopper", "Show hoppers", true);
    private final Setting<Boolean> dropper = new Setting<>("Dropper", "Show droppers", true);
    private final Setting<Boolean> dispenser = new Setting<>("Dispenser", "Show dispensers", true);
    private final Setting<Boolean> shulker = new Setting<>("Shulker", "Show shulkers", true);
    private final Setting<Boolean> barrel = new Setting<>("Barrel", "Show barrels", true);
    private final Setting<String> mode = new Setting<>("Mode", "ESP mode", "Box", new String[]{"Box", "Outline", "Fill"});
    private final Setting<Float> lineWidth = new Setting<>("LineWidth", "Line width", 1.5f, 0.5f, 5.0f);

    public StorageESP() {
        super("StorageESP", "Highlights storage blocks", Category.RENDER);
        addSetting(chest);
        addSetting(enderChest);
        addSetting(furnace);
        addSetting(hopper);
        addSetting(dropper);
        addSetting(dispenser);
        addSetting(shulker);
        addSetting(barrel);
        addSetting(mode);
        addSetting(lineWidth);
    }

    @EventTarget
    public void onRender3D(EventRender3D event) {
        if (mc.world == null) return;

        int r = 64;
        BlockPos playerPos = mc.player.getBlockPos();

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    if (mc.player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > r * r) continue;

                    Block block = mc.world.getBlockState(pos).getBlock();
                    Color color = null;

                    if ((block instanceof ChestBlock || block instanceof TrappedChestBlock) && chest.getValue()) color = new Color(255, 200, 0);
                    else if (block instanceof EnderChestBlock && enderChest.getValue()) color = new Color(150, 0, 255);
                    else if ((block instanceof FurnaceBlock || block instanceof BlastFurnaceBlock || block instanceof SmokerBlock) && furnace.getValue()) color = new Color(100, 100, 100);
                    else if (block instanceof HopperBlock && hopper.getValue()) color = new Color(80, 80, 80);
                    else if (block instanceof DropperBlock && dropper.getValue()) color = new Color(120, 120, 120);
                    else if (block instanceof DispenserBlock && dispenser.getValue()) color = new Color(140, 140, 140);
                    else if (block instanceof ShulkerBoxBlock && shulker.getValue()) color = new Color(255, 100, 200);
                    else if (block instanceof BarrelBlock && barrel.getValue()) color = new Color(160, 120, 60);

                    if (color != null) {
                        switch (mode.getValue()) {
                            case "Box" -> RenderUtil.drawBlockBox(event.getMatrices(), pos, color, lineWidth.getValue());
                            case "Outline" -> RenderUtil.drawBlockOutline(event.getMatrices(), pos, color, lineWidth.getValue());
                            case "Fill" -> RenderUtil.drawBlockFill(event.getMatrices(), pos, new Color(color.getRed(), color.getGreen(), color.getBlue(), 80));
                        }
                    }
                }
            }
        }
    }
}
