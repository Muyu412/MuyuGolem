package dev.muyu.golem.client.core.event;

public class ModEventCancellable extends ModEvent {

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

}
