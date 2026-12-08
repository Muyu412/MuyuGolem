package dev.muyu.golem.client.core.event;

public class ModEvent {

    protected boolean cancelled;

    public boolean isCancelled() {
        return this.cancelled;
    }

    public void setCancelled(boolean cancelled) {
        throw new RuntimeException("This event cannot be cancelled!");
    }
}
