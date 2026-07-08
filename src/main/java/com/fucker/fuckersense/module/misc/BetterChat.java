package com.fucker.fuckersense.module.misc;

import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;

public class BetterChat extends Module {

    private final Setting<Boolean> infinite = new Setting<>("Infinite", "Infinite chat history", true);
    private final Setting<Boolean> smooth = new Setting<>("Smooth", "Smooth chat animation", true);
    private final Setting<Boolean> timestamps = new Setting<>("Timestamps", "Show timestamps", true);
    private final Setting<Boolean> clearOnDisconnect = new Setting<>("ClearOnDisconnect", "Clear on disconnect", false);

    public BetterChat() {
        super("BetterChat", "Improves chat functionality", Category.MISC);
        addSetting(infinite);
        addSetting(smooth);
        addSetting(timestamps);
        addSetting(clearOnDisconnect);
    }

    public boolean infiniteHistory() { return infinite.getValue(); }
    public boolean smoothAnimation() { return smooth.getValue(); }
    public boolean showTimestamps() { return timestamps.getValue(); }
    public boolean clearOnDisconnect() { return clearOnDisconnect.getValue(); }
}
