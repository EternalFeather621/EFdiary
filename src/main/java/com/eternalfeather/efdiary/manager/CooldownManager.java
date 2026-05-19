package com.eternalfeather.efdiary.manager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {

    private final Map<UUID, Long> lastWriteTimes = new HashMap<UUID, Long>();

    public void markWrite(UUID uuid) {
        lastWriteTimes.put(uuid, System.currentTimeMillis());
    }

    public long getRemainingSeconds(UUID uuid, int cooldownSeconds) {
        if (!lastWriteTimes.containsKey(uuid)) {
            return 0;
        }

        long lastTime = lastWriteTimes.get(uuid);
        long now = System.currentTimeMillis();

        long passedSeconds = (now - lastTime) / 1000L;
        long remaining = cooldownSeconds - passedSeconds;

        if (remaining < 0) {
            return 0;
        }

        return remaining;
    }

    public boolean isCoolingDown(UUID uuid, int cooldownSeconds) {
        return getRemainingSeconds(uuid, cooldownSeconds) > 0;
    }
}