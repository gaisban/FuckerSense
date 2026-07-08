package com.fucker.fuckersense.module;

import java.util.function.Consumer;

public class Setting<T> {
    private final String name;
    private final String description;
    private T value;
    private final T min;
    private final T max;
    private final T[] modes;
    private Consumer<T> onChange;
    private final Setting<?> parent;
    private final String parentMode;

    public Setting(String name, String description, T value) {
        this(name, description, value, null, null, null, null, null);
    }

    public Setting(String name, String description, T value, T min, T max) {
        this(name, description, value, min, max, null, null, null);
    }

    public Setting(String name, String description, T value, T[] modes) {
        this(name, description, value, null, null, modes, null, null);
    }

    public Setting(String name, String description, T value, Setting<?> parent, String parentMode) {
        this(name, description, value, null, null, null, parent, parentMode);
    }

    @SuppressWarnings("unchecked")
    private Setting(String name, String description, T value, T min, T max, T[] modes, Setting<?> parent, String parentMode) {
        this.name = name;
        this.description = description;
        this.value = value;
        this.min = min;
        this.max = max;
        this.modes = modes;
        this.parent = parent;
        this.parentMode = parentMode;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public T getValue() {
        return value;
    }

    @SuppressWarnings("unchecked")
    public void setValue(Object value) {
        try {
            this.value = (T) value;
        } catch (ClassCastException e) {
            // ignore
        }
        this.value = value;
        if (onChange != null) {
            onChange.accept(value);
        }
    }

    public T getMin() {
        return min;
    }

    public T getMax() {
        return max;
    }

    public T[] getModes() {
        return modes;
    }

    public boolean isVisible() {
        if (parent == null) return true;
        return parentMode.equals(String.valueOf(parent.getValue()));
    }

    public Setting<T> onChange(Consumer<T> consumer) {
        this.onChange = consumer;
        return this;
    }

    public boolean isBoolean() {
        return value instanceof Boolean;
    }

    public boolean isNumber() {
        return value instanceof Number;
    }

    public boolean isMode() {
        return modes != null;
    }
}
