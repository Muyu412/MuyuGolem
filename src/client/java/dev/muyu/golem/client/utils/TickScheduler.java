package dev.muyu.golem.client.utils;

import dev.muyu.golem.client.core.event.events.TickEvent;
import dev.muyu.golem.client.core.eventbus.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

public class TickScheduler {
    private static final List<Executable> EXECUTABLES = new ArrayList<>();

    @SubscribeEvent
    public void onTickStart(TickEvent.ClientTickStart event) {
        if (EXECUTABLES.isEmpty()) {
            return;
        }

        // Snapshot current tasks so tasks scheduled during execution run on future ticks
        List<Executable> snapshot = new ArrayList<>(EXECUTABLES);
        List<Executable> completed = new ArrayList<>();

        for (Executable executable : snapshot) {
            if (executable.delayTicks > 0) {
                executable.delayTicks--;
                continue;
            }

            try {
                executable.runnable.run();
            } catch (Throwable t) {
                t.printStackTrace();
            } finally {
                completed.add(executable);
            }
        }

        if (!completed.isEmpty()) {
            EXECUTABLES.removeAll(completed);
        }
    }

    public static void tickExecute(Runnable runnable) {
        tickExecute(runnable, 0);
    }

    public static void tickExecute(Runnable runnable, int delayTicks) {
        if (runnable == null) {
            return;
        }
        EXECUTABLES.add(new Executable(runnable, Math.max(0, delayTicks)));
    }

    private static final class Executable {
        private final Runnable runnable;
        private int delayTicks;

        private Executable(Runnable runnable, int delayTicks) {
            this.runnable = runnable;
            this.delayTicks = delayTicks;
        }
    }
}