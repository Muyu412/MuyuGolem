package dev.muyu.golem.client;

import dev.muyu.golem.client.core.eventbus.EventBus;
import net.fabricmc.api.ClientModInitializer;

import java.util.List;

public class MuyuGolemClient implements ClientModInitializer {

	public static final EventBus EVENT_BUS = new EventBus();
	public static int tickCount = 0;

	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.

		List.of(

		).forEach(EVENT_BUS::register);
	}
}