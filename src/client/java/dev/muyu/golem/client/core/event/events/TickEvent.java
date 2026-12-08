package dev.muyu.golem.client.core.event.events;

import dev.muyu.golem.client.core.event.ModEvent;

public abstract class TickEvent extends ModEvent {

    public static class ClientTickStart extends TickEvent {
    }

    public static class ClientTickEnd extends TickEvent {
    }

    public static class ServerTick extends TickEvent {
    }
}
