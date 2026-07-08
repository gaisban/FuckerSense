package com.fucker.fuckersense.module.misc;

import com.fucker.fuckersense.event.EventTick;
import com.fucker.fuckersense.module.Category;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectServerScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;

public class AutoReconnect extends Module {

    private final Setting<Integer> delay = new Setting<>("Delay", "Reconnect delay (seconds)", 5, 1, 30);

    private ServerInfo lastServer = null;
    private long disconnectTime = 0;
    private boolean reconnecting = false;

    public AutoReconnect() {
        super("AutoReconnect", "Auto reconnect to last server", Category.MISC, -1);
        addSetting(delay);
    }

    @Override
    public void onEnable() {
        // Store current server info when enabled
    }

    public void onTick(EventTick event) {
        if (mc.player == null && mc.currentScreen != null && lastServer != null) {
            if (!reconnecting) {
                disconnectTime = System.currentTimeMillis();
                reconnecting = true;
            }

            if (System.currentTimeMillis() - disconnectTime >= delay.getValue() * 1000) {
                // 1.21.4: ConnectScreen.connect(MinecraftClient, ServerAddress, ServerInfo, CookieStorage)
                // Or use simpler approach: connect via ServerAddress
                // mc.setScreen(new ConnectScreen(new TitleScreen(), mc, ServerAddress.parse(lastServer.address), lastServer, false, null));
                // Simplified for 1.21.4:
                if (mc.currentScreen != null) {
                    ConnectScreen.connect(mc, ServerAddress.parse(lastServer.address), lastServer, null);
                }
                reconnecting = false;
            }
        } else {
            reconnecting = false;
        }
    }

    public void setLastServer(ServerInfo server) {
        this.lastServer = server;
    }
}