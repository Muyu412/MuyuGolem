package dev.muyu.golem.client.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.awt.*;

public class ChatUtils {
    private static final MutableComponent PREFIX = Component.literal("§d[Muyu] ");

    public static void modMessage(String message) {
        modMessage(Component.literal(message).withColor(Color.WHITE.getRGB()), true);
    }

    public static void modMessage(Component message, boolean prefix) {
        Minecraft mc = Minecraft.getInstance();

        mc.execute(() -> {
            MutableComponent component = Component.empty();
            if (prefix) component.append(PREFIX);

            component.append(message);
            if (mc.player != null) {
                mc.player.sendSystemMessage(component);
            }
        });
    }
}
