package dev.muyu.golem.client.core.listeners;

import dev.muyu.golem.client.core.event.events.ChatEvent;
import dev.muyu.golem.client.core.event.events.PacketEvent;
import dev.muyu.golem.client.core.event.events.TickEvent;
import dev.muyu.golem.client.core.eventbus.EventPriority;
import dev.muyu.golem.client.core.eventbus.SubscribeEvent;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static dev.muyu.golem.client.MuyuGolemClient.EVENT_BUS;

public class CustomListener {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onPacketReceived(PacketEvent.Received event) {
        if (event.packet instanceof ClientboundSystemChatPacket(
                Component content, boolean overlay
        )) {
            String unformatted = ChatFormatting.stripFormatting(content.getString());
            if (overlay) {
                ChatEvent.Overlay chatEvent = new ChatEvent.Overlay(content, unformatted);
                EVENT_BUS.post(chatEvent);

                if (chatEvent.isCancelled()) {
                    event.setCancelled(true);
                }
            } else {
                ChatEvent chatEvent = new ChatEvent(content, unformatted);
                EVENT_BUS.post(chatEvent);
                if (chatEvent.isCancelled()) {
                    event.setCancelled(true);
                }
            }
        } else if (event.packet instanceof ClientboundPingPacket) {
            var serverTickEvent = new TickEvent.ServerTick();
            EVENT_BUS.post(serverTickEvent);
        }
    }
}
