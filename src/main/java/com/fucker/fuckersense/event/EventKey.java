package com.fucker.fuckersense.event;

public class EventKey extends Event {
    private final int key;
    private final int action;

    public EventKey(int key, int action) {
        this.key = key;
        this.action = action;
    }

    public int getKey() { return key; }
    public int getAction() { return action; }
}
