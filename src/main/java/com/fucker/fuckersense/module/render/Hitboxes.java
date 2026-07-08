package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class Hitboxes extends Module {

    private final Setting<Float> size = new Setting<>("Size", "Hitbox expansion", 0.1f, 0.0f, 1.0f);
    private final Setting<Boolean> players = new Setting<>("Players", "Expand player hitboxes", true);
    private final Setting<Boolean> mobs = new Setting<>("Mobs", "Expand mob hitboxes", true);

    public Hitboxes() {
        super("Hitboxes", "Expands entity hitboxes", Category.RENDER);
        addSetting(size);
        addSetting(players);
        addSetting(mobs);
    }

    public float getExpansion() {
        return isEnabled() ? size.getValue() : 0.0f;
    }
}
