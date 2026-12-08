package dev.muyu.golem.client.core.listeners;

import dev.muyu.golem.client.MuyuGolemClient;
import dev.muyu.golem.client.core.event.events.TickEvent;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.resources.Identifier;

import static dev.muyu.golem.client.MuyuGolemClient.EVENT_BUS;

public class CoreListener {

    public static void initialize() {
        // Client Tick Events
        ClientTickEvents.START_CLIENT_TICK.register(_mc -> {
            EVENT_BUS.post(new TickEvent.ClientTickStart());
        });

        ClientTickEvents.END_CLIENT_TICK.register(_mc -> {
            EVENT_BUS.post(new TickEvent.ClientTickEnd());
            MuyuGolemClient.tickCount++;
        });

        EVENT_BUS.register(new CustomListener());
    }
}
