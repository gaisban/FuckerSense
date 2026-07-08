package com.fucker.fuckersense.module;

import com.fucker.fuckersense.FuckerSense;
import com.fucker.fuckersense.util.FuckerLogger;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    private final String name;
    private final String description;
    private final Category category;
    private int keyBind;
    private boolean enabled;
    private boolean hidden;

    private final List<Setting<?>> settings = new ArrayList<>();

    public Module(String name, String description, Category category, int keyBind) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.keyBind = keyBind;
        this.enabled = false;
        this.hidden = false;
    }

    public Module(String name, String description, Category category) {
        this(name, description, category, -1);
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (enabled) {
            onEnable();
            FuckerSense.INSTANCE.getEventManager().register(this);
        } else {
            onDisable();
            FuckerSense.INSTANCE.getEventManager().unregister(this);
        }
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}

    public void addSetting(Setting<?> setting) {
        settings.add(setting);
    }

    public List<Setting<?>> getSettings() {
        return settings;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public int getKeyBind() {
        return keyBind;
    }

    public void setKeyBind(int keyBind) {
        this.keyBind = keyBind;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isHidden() {
        return hidden;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    public String getDisplayName() {
        return name;
    }
}