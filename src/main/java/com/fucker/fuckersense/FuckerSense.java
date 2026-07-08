package com.fucker.fuckersense;

import com.fucker.fuckersense.config.ConfigManager;
import com.fucker.fuckersense.event.EventManager;
import com.fucker.fuckersense.gui.clickgui.ClickGui;
import com.fucker.fuckersense.gui.hud.HUDManager;
import com.fucker.fuckersense.module.ModuleManager;
import com.fucker.fuckersense.util.FuckerLogger;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class FuckerSense implements ClientModInitializer {
    public static final String NAME = "FuckerSense";
    public static final String VERSION = "1.0.0";
    public static final String PREFIX = "\u00a7c[\u00a7fFucker\u00a7c]\u00a7r ";

    public static FuckerSense INSTANCE;
    public static MinecraftClient mc = MinecraftClient.getInstance();

    private ModuleManager moduleManager;
    private EventManager eventManager;
    private ConfigManager configManager;
    private ClickGui clickGui;
    private HUDManager hudManager;

    private KeyBinding clickGuiKey;
    private KeyBinding arrayListKey;

    @Override
    public void onInitializeClient() {
        INSTANCE = this;
        FuckerLogger.info("Initializing " + NAME + " v" + VERSION);

        // Initialize core systems
        eventManager = new EventManager();
        moduleManager = new ModuleManager();
        configManager = new ConfigManager();
        clickGui = new ClickGui();
        hudManager = new HUDManager();

        // Register keybindings
        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.fuckersense.clickgui",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "category.fuckersense.main"
        ));

        arrayListKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.fuckersense.arraylist",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            "category.fuckersense.main"
        ));

        // Register tick event
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (clickGuiKey.wasPressed()) {
                mc.setScreen(clickGui);
            }

            // Update all modules
            moduleManager.onTick();
        });

        // Load configs
        configManager.load();

        FuckerLogger.info(NAME + " v" + VERSION + " loaded successfully!");
        FuckerLogger.info("Press RIGHT_SHIFT to open ClickGUI");
    }

    public ModuleManager getModuleManager() {
        return moduleManager;
    }

    public EventManager getEventManager() {
        return eventManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public ClickGui getClickGui() {
        return clickGui;
    }

    public HUDManager getHudManager() {
        return hudManager;
    }
}
