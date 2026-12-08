package dev.muyu.golem.client.core.event.events;

import dev.muyu.golem.client.core.event.ModEventCancellable;
import net.minecraft.network.chat.Component;

public class ChatEvent extends ModEventCancellable {

    public final Component component;
    public final String unformatted;

    public ChatEvent(Component component, String unformatted) {
        this.component = component;
        this.unformatted = unformatted;
    }

    public static class Overlay extends ChatEvent {
        public Overlay(Component component, String unformatted) {
            super(component, unformatted);
        }
    }
}
