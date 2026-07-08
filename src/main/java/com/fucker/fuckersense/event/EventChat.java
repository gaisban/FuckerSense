package com.fucker.fuckersense.event;

import net.minecraft.text.Text;

public class EventChat extends Event {
    private Text message;

    public EventChat(Text message) {
        this.message = message;
    }

    public Text getMessage() {
        return message;
    }

    public void setMessage(Text message) {
        this.message = message;
    }
}
