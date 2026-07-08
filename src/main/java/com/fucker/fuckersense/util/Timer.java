package com.fucker.fuckersense.util;

public class Timer {
    private long lastTime = System.currentTimeMillis();

    public boolean hasTimeElapsed(long ms) {
        return System.currentTimeMillis() - lastTime >= ms;
    }

    public void reset() {
        lastTime = System.currentTimeMillis();
    }

    public long getElapsedTime() {
        return System.currentTimeMillis() - lastTime;
    }
}