package com.fucker.fuckersense.module.misc;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class NameProtect extends Module {

    private final Setting<String> name = new Setting<>("Name", "Protected name", "Fucker");
    private final Setting<Boolean> allPlayers = new Setting<>("AllPlayers", "Protect all player names", false);

    public NameProtect() {
        super("NameProtect", "Hides your real username", Category.MISC);
        addSetting(name);
        addSetting(allPlayers);
    }

    public String protectName(String original) {
        if (!isEnabled()) return original;
        if (mc.player != null && original.equals(mc.player.getName().getString())) {
            return name.getValue();
        }
        if (allPlayers.getValue()) {
            return "Player";
        }
        return original;
    }
}
