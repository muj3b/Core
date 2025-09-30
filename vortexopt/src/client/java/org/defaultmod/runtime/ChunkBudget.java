package org.defaultmod.runtime;

import org.defaultmod.config.DefaultConfig;

public final class ChunkBudget {
    private static int tokens = 0;
    private ChunkBudget() {}

    public static void onFrame() {
        if (!DefaultConfig.Client.ChunkRebuild.budgetEnabled) return;
        tokens = DefaultConfig.Client.ChunkRebuild.rebuildsPerFrame;
    }

    public static boolean tryAcquire() {
        if (!DefaultConfig.Client.ChunkRebuild.budgetEnabled) return true;
        if (tokens > 0) { tokens--; return true; }
        return false;
    }
}

