/*
Copyright (C) 2026 Yager400

This file is part of this project, released under the terms of
the GNU General Public License v3.0.
See the LICENSE file for details.
 */
package com.github.yager400.neologinto;

import com.github.yager400.loginto.common.utils.LoggingUtils;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

@EventBusSubscriber(modid = NeoLoginTo.modID)
public class Scheduler {

    public static final String LATER = "later";
    public static final String TIMER = "timer";

    private static final Map<UUID, Scheduler> schedulers = new LinkedHashMap<>();
    private static final Queue<Scheduler> pending = new ConcurrentLinkedQueue<>();

    public final UUID taskUUID;
    public final Consumer<Scheduler> consumer;
    public final String taskType;
    public final long delay;
    public final long time;

    private long remaining;
    private volatile boolean cancelled;

    private Scheduler(Consumer<Scheduler> consumer, String taskType, long delay, long time) {
        this.taskUUID = UUID.randomUUID();
        this.consumer = consumer;
        this.taskType = taskType;
        this.delay = delay;
        this.time = time;
        this.remaining = Math.max(1, delay);
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        Scheduler added;
        while ((added = pending.poll()) != null) {
            schedulers.put(added.taskUUID, added);
        }

        Iterator<Scheduler> iterator = schedulers.values().iterator();
        while (iterator.hasNext()) {
            Scheduler task = iterator.next();

            if (task.cancelled) {
                iterator.remove();
                continue;
            }

            if (--task.remaining > 0) {
                continue;
            }

            try {
                task.consumer.accept(task);
            } catch (Exception e) {
                LoggingUtils.err("Task error %s (%s)", task.taskUUID.toString(), task.taskType);
            }

            if (TIMER.equals(task.taskType) && !task.cancelled) {
                task.remaining = task.time;
            } else {
                iterator.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        pending.clear();
        schedulers.clear();
    }

    public static Scheduler runLater(Consumer<Scheduler> task, long delay) {
        Scheduler scheduler = new Scheduler(task, LATER, delay, 0);
        pending.add(scheduler);
        return scheduler;
    }

    public static Scheduler runTimer(Consumer<Scheduler> task, long delay, long time) {
        Scheduler scheduler = new Scheduler(task, TIMER, delay, Math.max(1, time));
        pending.add(scheduler);
        return scheduler;
    }

    public void cancel() {
        cancelled = true;
    }
}