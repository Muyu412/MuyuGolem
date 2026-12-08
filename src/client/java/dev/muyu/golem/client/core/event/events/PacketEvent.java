package dev.muyu.golem.client.core.event.events;

import dev.muyu.golem.client.core.event.ModEventCancellable;
import net.minecraft.network.protocol.Packet;

public abstract class PacketEvent extends ModEventCancellable {
    public final Packet<?> packet;

    public PacketEvent(Packet<?> packet) {
        this.packet = packet;
    }

    public static class Received extends PacketEvent {

        public Received(Packet<?> packet) {
            super(packet);
        }
    }

    public static class Sent extends PacketEvent {

        public Sent(Packet<?> packet) {
            super(packet);
        }
    }

}
