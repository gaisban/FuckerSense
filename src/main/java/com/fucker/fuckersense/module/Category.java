package com.fucker.fuckersense.module;

public enum Category {
    COMBAT("Combat", 0xFFFF6B8A),
    MOVEMENT("Movement", 0xFF4A5AF0),
    PLAYER("Player", 0xFF64C864),
    RENDER("Render", 0xFFFFD700),
    WORLD("World", 0xFF00CED1),
    MISC("Misc", 0xFFDA70D6);

    private final String name;
    private final int color;

    Category(String name, int color) {
        this.name = name;
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public int getColor() {
        return color;
    }
}
