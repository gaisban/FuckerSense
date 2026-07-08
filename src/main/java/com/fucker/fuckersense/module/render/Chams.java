package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class Chams extends Module {

    private final Setting<Boolean> players = new Setting<>("Players", "Show player chams", true);
    private final Setting<Boolean> mobs = new Setting<>("Mobs", "Show mob chams", true);
    private final Setting<Boolean> throughWalls = new Setting<>("ThroughWalls", "See through walls", true);
    private final Setting<Boolean> colored = new Setting<>("Colored", "Use custom colors", true);

    public Chams() {
        super("Chams", "See entities through walls", Category.RENDER);
        addSetting(players);
        addSetting(mobs);
        addSetting(throughWalls);
        addSetting(colored);
    }

    public boolean shouldRenderChams() {
        return isEnabled();
    }

    public boolean shouldSeeThroughWalls() {
        return throughWalls.getValue();
    }
}
