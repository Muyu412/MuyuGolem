package dev.muyu.golem.client.core.event.events.golem;

import dev.muyu.golem.client.core.event.ModEvent;

public class GolemKilledEvent extends ModEvent {
    public final int firstPlaceDamage, playerDamage, playerPosition, zealotsContributed;

    public GolemKilledEvent(int firstPlaceDamage, int playerDamage, int playerPosition, int zealotsContributed) {
        this.firstPlaceDamage = firstPlaceDamage;
        this.playerDamage = playerDamage;
        this.playerPosition = playerPosition;
        this.zealotsContributed = zealotsContributed;
    }
}
