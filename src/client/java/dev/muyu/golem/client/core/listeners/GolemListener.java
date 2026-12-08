package dev.muyu.golem.client.core.listeners;

import dev.muyu.golem.client.MuyuGolemClient;
import dev.muyu.golem.client.core.event.events.ChatEvent;
import dev.muyu.golem.client.core.event.events.golem.GolemKilledEvent;
import dev.muyu.golem.client.core.eventbus.SubscribeEvent;
import dev.muyu.golem.client.utils.ChatUtils;
import dev.muyu.golem.client.utils.NumberUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GolemListener {

    private static final Pattern FIRST_DMG_PATTERN = Pattern.compile("^1st Damager - .+ - ([\\d,]+)$");
    private static final Pattern YOUR_DMG_PATTERN = Pattern.compile("^Your Damage: ([\\d,]+) (?:\\(NEW RECORD!\\) )?\\(Position #(\\d+)\\)$");
    private static final Pattern ZEALOT_PATTERN = Pattern.compile("^Zealots Contributed: ([\\d,]+)/([\\d,]+)$");

    private boolean isReading = false;
    private long startTime = 0;

    // Target fields
    private Integer firstPlaceDamage = 0;
    private Integer yourDamage = 0;
    private Integer yourPosition = 0;
    private Integer zealotsContributed = 0;

    @SubscribeEvent
    public void onChat(ChatEvent event) {
        String message = event.unformatted.trim();

        // 1. Start block
        if (message.equals("END STONE PROTECTOR DOWN!")) {
            isReading = true;
            startTime = System.currentTimeMillis();
            firstPlaceDamage = 0;
            yourDamage = 0;
            yourPosition = 0;
            zealotsContributed = 0;
            return;
        }

        // Timeout check (200ms window for lag safety)
        if (!isReading || (System.currentTimeMillis() - startTime > 1000)) {
            isReading = false;
            return;
        }

        // 2. 1st Place Damage (handles players with or without ranks like [MVP+])
        Matcher firstMatcher = FIRST_DMG_PATTERN.matcher(message);
        if (firstMatcher.matches()) {
            firstPlaceDamage = NumberUtils.parseIntOrNull(firstMatcher.group(1).replace(",", ""));
            return;
        }

        // 3. Your Damage & Position
        Matcher yourMatcher = YOUR_DMG_PATTERN.matcher(message);
        if (yourMatcher.matches()) {
            yourDamage = NumberUtils.parseIntOrNull(yourMatcher.group(1).replace(",", ""));
            yourPosition = Integer.parseInt(yourMatcher.group(2));
            return;
        }

        // 4. Zealots Contributed (End of summary)
        Matcher zealotMatcher = ZEALOT_PATTERN.matcher(message);
        if (zealotMatcher.matches()) {
            zealotsContributed = NumberUtils.parseIntOrNull(zealotMatcher.group(1).replace(",", ""));
            isReading = false;
            if (firstPlaceDamage == null || yourDamage == null || yourPosition == null || zealotsContributed == null) {
                ChatUtils.modMessage(String.format(
                        "Failed to parse boss stats (1st=%s, dmg=%s, position=%s, zealots=%s). Please contact the developer!",
                        firstPlaceDamage, yourDamage, yourPosition, zealotsContributed
                ));
                return;
            }
            MuyuGolemClient.EVENT_BUS.post(new GolemKilledEvent(firstPlaceDamage, yourDamage, yourPosition, zealotsContributed));
        }
    }
}
