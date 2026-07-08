package com.fucker.fuckersense.config;

import com.fucker.fuckersense.FuckerSense;
import com.fucker.fuckersense.module.Module;
import com.fucker.fuckersense.module.Setting;
import com.fucker.fuckersense.util.FuckerLogger;
import com.google.gson.*;

import java.io.*;
import java.nio.file.*;
import java.util.Map;

public class ConfigManager {
    private final File configDir;
    private final File configFile;
    private final Gson gson;

    public ConfigManager() {
        configDir = new File("config/fuckersense");
        configFile = new File(configDir, "config.json");
        gson = new GsonBuilder().setPrettyPrinting().create();

        if (!configDir.exists()) {
            configDir.mkdirs();
        }
    }

    public void save() {
        try {
            JsonObject config = new JsonObject();

            for (Module module : FuckerSense.INSTANCE.getModuleManager().getModules()) {
                JsonObject moduleConfig = new JsonObject();
                moduleConfig.addProperty("enabled", module.isEnabled());
                moduleConfig.addProperty("key", module.getKeyBind());

                JsonObject settings = new JsonObject();
                for (Setting<?> setting : module.getSettings()) {
                    settings.addProperty(setting.getName(), String.valueOf(setting.getValue()));
                }
                moduleConfig.add("settings", settings);

                config.add(module.getName(), moduleConfig);
            }

            Files.write(configFile.toPath(), gson.toJson(config).getBytes());
            FuckerLogger.info("Config saved successfully!");
        } catch (Exception e) {
            FuckerLogger.error("Failed to save config: " + e.getMessage());
        }
    }

    public void load() {
        if (!configFile.exists()) {
            FuckerLogger.info("No config found, using defaults.");
            return;
        }

        try {
            String content = new String(Files.readAllBytes(configFile.toPath()));
            JsonObject config = JsonParser.parseString(content).getAsJsonObject();

            for (Module module : FuckerSense.INSTANCE.getModuleManager().getModules()) {
                if (!config.has(module.getName())) continue;

                JsonObject moduleConfig = config.getAsJsonObject(module.getName());

                if (moduleConfig.has("enabled") && moduleConfig.get("enabled").getAsBoolean()) {
                    module.setEnabled(true);
                }

                if (moduleConfig.has("settings")) {
                    JsonObject settings = moduleConfig.getAsJsonObject("settings");
                    for (Setting<?> setting : module.getSettings()) {
                        if (settings.has(setting.getName())) {
                            loadSetting(setting, settings.get(setting.getName()).getAsString());
                        }
                    }
                }
            }

            FuckerLogger.info("Config loaded successfully!");
        } catch (Exception e) {
            FuckerLogger.error("Failed to load config: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private <T> void loadSetting(Setting<T> setting, String value) {
        try {
            T defaultValue = setting.getValue();
            if (defaultValue instanceof Boolean) {
                ((Setting<Boolean>) setting).setValue(Boolean.parseBoolean(value));
            } else if (defaultValue instanceof Integer) {
                ((Setting<Integer>) setting).setValue(Integer.parseInt(value));
            } else if (defaultValue instanceof Float) {
                ((Setting<Float>) setting).setValue(Float.parseFloat(value));
            } else if (defaultValue instanceof Double) {
                ((Setting<Double>) setting).setValue(Double.parseDouble(value));
            } else if (defaultValue instanceof String) {
                ((Setting<String>) setting).setValue(value);
            }
        } catch (Exception e) {
            FuckerLogger.warn("Failed to load setting " + setting.getName());
        }
    }
}
