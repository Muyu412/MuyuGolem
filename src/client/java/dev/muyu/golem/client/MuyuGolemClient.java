package dev.muyu.golem.client;

import dev.muyu.golem.client.core.eventbus.EventBus;
import dev.muyu.golem.client.core.listeners.CoreListener;
import dev.muyu.golem.client.core.listeners.GolemListener;
import dev.muyu.golem.client.feature.GolemQOL;
import dev.muyu.golem.client.utils.TickScheduler;
import net.fabricmc.api.ClientModInitializer;

import java.util.List;

public class MuyuGolemClient implements ClientModInitializer {

	public static final EventBus EVENT_BUS = new EventBus();
	public static int tickCount = 0;

	@Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.

		CoreListener.initialize();

		List.of(
				new GolemListener(),
				new TickScheduler(),
				new GolemQOL()
		).forEach(EVENT_BUS::register);
	}
}