package dev.muyu.golem.client.feature;

import dev.muyu.golem.client.core.event.events.ChatEvent;
import dev.muyu.golem.client.core.event.events.golem.GolemKilledEvent;
import dev.muyu.golem.client.core.eventbus.SubscribeEvent;
import dev.muyu.golem.client.utils.ChatUtils;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.level.block.LevelEvent;

import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

public class GolemQOL {

    private static final String GOLEM_SPAWNING_MESSAGE = "The ground begins to shake as an End Stone Protector rises from below!";
    private static final String GOLEM_SPAWNED_MESSAGE = "BEWARE - An Endstone Protector has risen!";

    private int spawnTickRemaining; // Server Tick

    private long joinedLobbyAt;
    private long golemSpawnedAt;

    public GolemQOL() {
        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((server, world) -> {
            onWorldChange();
        });
    }

    private void onWorldChange() {
        long currentTime = System.currentTimeMillis();
        joinedLobbyAt = currentTime;
        golemSpawnedAt = currentTime; // prevents kill time = 0s when joined a spawned lobby
    }

    @SubscribeEvent
    public void onChatEvent(ChatEvent event) {
        long currentTime = System.currentTimeMillis();
        switch (event.unformatted) {
            case GOLEM_SPAWNING_MESSAGE -> {
                spawnTickRemaining = 400; // 400 ticks = 20s
                ChatUtils.modMessage(String.format("Lobby took %.0fs to reach stage 5.", (currentTime - joinedLobbyAt) / 1000.0));
            }
            case GOLEM_SPAWNED_MESSAGE -> {
                golemSpawnedAt = System.currentTimeMillis();
            }
        }
    }

    @SubscribeEvent
    public void onGolemKilled(GolemKilledEvent event) {

        double killTimeSecond = golemSpawnedAt > 0
                ? Math.max(0.0, (System.currentTimeMillis() - golemSpawnedAt) / 1000.0)
                : 0.0;

        double dps = killTimeSecond > 0 ? event.playerDamage / killTimeSecond : 0.0;

        int baseQuality = calculateBaseQuality(event.playerPosition, event.playerDamage);
        double damageWeight = event.firstPlaceDamage > 0 ? 50.0 * event.playerDamage / event.firstPlaceDamage : 0.0;
        int zealotWeight = Math.clamp(event.zealotsContributed, 0, 100);
        double weighting = baseQuality + zealotWeight + damageWeight;

        Component weightingMessage = getWeightingComponent(baseQuality, event.playerPosition, damageWeight, zealotWeight, weighting);

        Component message = Component.empty()
                .append(Component.literal(String.format("§aEndstone Protector defeated in §e%.1fs§a!\n", killTimeSecond)))
                .append(weightingMessage)
                .append(Component.literal(String.format("§8| §7DPS: §c%,.0f", dps)));

        ChatUtils.modMessage(message, true);
    }

    private static final NavigableMap<Integer, Integer> qualityByRank = new TreeMap<>(){{
        put(1, 200);put(2, 175);put(3, 150);put(4, 125);
        put(5, 110);put(6, 100);put(9, 90);put(11, 80);
    }};

    private static int calculateBaseQuality(int rank, int damageDealt) {
        if (rank > 12) {
            return damageDealt > 1 ? 70 : 10;
        }
        Map.Entry<Integer, Integer> entry = qualityByRank.floorEntry(rank);
        return entry != null ? entry.getValue() : 10;
    }

    private static Component getWeightingComponent(int baseQuality, int position, double damageWeight, int zealotWeight, double weighting) {
        Component hoverText = Component.literal(String.format(
                """
                        §6§lQuality Breakdown
                        §7Base: §b+%d §8(#%d)
                        §7Damage: §e+%.0f §8(%.1f%% of 1st)
                        §7Zealots: §d+%d §8(/100)
                        §7Total: §a§l%.0f""",
                baseQuality, position,
                damageWeight, damageWeight * 2,
                zealotWeight,
                weighting
        ));

        return Component.literal(String.format(" §8• §7Weighting: §b%.0f ", weighting))
                .withStyle(style -> style.withHoverEvent(new HoverEvent.ShowText(hoverText)));
    }
}
