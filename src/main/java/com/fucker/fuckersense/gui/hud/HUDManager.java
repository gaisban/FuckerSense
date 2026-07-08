package com.fucker.fuckersense.gui.hud;

import com.fucker.fuckersense.FuckerSense;
import com.fucker.fuckersense.event.EventRender2D;
import com.fucker.fuckersense.event.EventTarget;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.render.*;

public class HUDManager {

    public HUDManager() {
        FuckerSense.INSTANCE.getEventManager().register(this);
    }

    @EventTarget
    public void onRender2D(EventRender2D event) {
        // HUD modules render themselves
    }
}
