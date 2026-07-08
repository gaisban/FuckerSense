package com.fucker.fuckersense.module.render;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;

public class Fullbright extends Module {
    private double oldGamma;

    public Fullbright() {
        super("Fullbright", "Maximum brightness everywhere", Category.RENDER);
    }

    @Override
    public void onEnable() {
        oldGamma = mc.options.getGamma().getValue();
        mc.options.getGamma().setValue(100.0);
    }

    @Override
    public void onDisable() {
        mc.options.getGamma().setValue(oldGamma);
    }
}
