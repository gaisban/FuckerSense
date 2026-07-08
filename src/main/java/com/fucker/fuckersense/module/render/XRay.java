package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;

public class XRay extends Module {

    private final Setting<Boolean> diamond = new Setting<>("Diamond", "Show diamonds", true);
    private final Setting<Boolean> iron = new Setting<>("Iron", "Show iron", true);
    private final Setting<Boolean> gold = new Setting<>("Gold", "Show gold", true);
    private final Setting<Boolean> emerald = new Setting<>("Emerald", "Show emeralds", true);
    private final Setting<Boolean> redstone = new Setting<>("Redstone", "Show redstone", true);
    private final Setting<Boolean> lapis = new Setting<>("Lapis", "Show lapis", true);
    private final Setting<Boolean> coal = new Setting<>("Coal", "Show coal", false);
    private final Setting<Boolean> chests = new Setting<>("Chests", "Show chests", true);
    private final Setting<Boolean> spawners = new Setting<>("Spawners", "Show spawners", true);
    private final Setting<Boolean> ancientDebris = new Setting<>("AncientDebris", "Show ancient debris", true);
    private final Setting<Integer> opacity = new Setting<>("Opacity", "Block opacity", 160, 0, 255);

    public XRay() {
        super("XRay", "See ores through walls", Category.RENDER);
        addSetting(diamond);
        addSetting(iron);
        addSetting(gold);
        addSetting(emerald);
        addSetting(redstone);
        addSetting(lapis);
        addSetting(coal);
        addSetting(chests);
        addSetting(spawners);
        addSetting(ancientDebris);
        addSetting(opacity);
    }

    @Override
    public void onEnable() {
        mc.worldRenderer.reload();
    }

    @Override
    public void onDisable() {
        mc.worldRenderer.reload();
    }

    public boolean shouldRender(Block block) {
        if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) return diamond.getValue();
        if (block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE) return iron.getValue();
        if (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE) return gold.getValue();
        if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) return emerald.getValue();
        if (block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE) return redstone.getValue();
        if (block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE) return lapis.getValue();
        if (block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE) return coal.getValue();
        if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST || block == Blocks.ENDER_CHEST) return chests.getValue();
        if (block == Blocks.SPAWNER) return spawners.getValue();
        if (block == Blocks.ANCIENT_DEBRIS) return ancientDebris.getValue();
        return false;
    }

    public int getOpacity() {
        return opacity.getValue();
    }
}
