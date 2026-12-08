package dev.muyu.golem.client.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;

import java.util.HashSet;

public class PacketUtils {
    public static final HashSet<Packet<?>> ignoredPackets = new HashSet<>();

    public static void sendPacketWithoutEvent(Packet<?> packet) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            throw new IllegalStateException("Cannot send packet with null connection");
        }

        ignoredPackets.add(packet);
        connection.send(packet);
    }
}
