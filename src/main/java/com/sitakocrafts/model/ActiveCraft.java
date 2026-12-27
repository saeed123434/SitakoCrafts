package com.sitakocrafts.model;

import com.sitakocrafts.util.ItemSerializer;
import java.util.UUID;
import org.bukkit.inventory.ItemStack;

public class ActiveCraft {
    private final UUID craftId;
    private final UUID playerUuid;
    private final String recipeId;
    private final byte[] resultItemBytes;
    private final long startTimeEpochMs;
    private final long endTimeEpochMs;
    private boolean claimed;

    public ActiveCraft(UUID craftId, UUID playerUuid, String recipeId, byte[] resultItemBytes, long startTimeEpochMs, long endTimeEpochMs, boolean claimed) {
        this.craftId = craftId != null ? craftId : UUID.randomUUID();
        this.playerUuid = playerUuid;
        this.recipeId = recipeId;
        this.resultItemBytes = resultItemBytes != null ? (byte[])resultItemBytes.clone() : new byte[]{};
        this.startTimeEpochMs = startTimeEpochMs;
        this.endTimeEpochMs = endTimeEpochMs;
        this.claimed = claimed;
    }

    public UUID getCraftId() {
        return this.craftId;
    }

    public UUID getPlayerUuid() {
        return this.playerUuid;
    }

    public String getRecipeId() {
        return this.recipeId;
    }

    public byte[] getResultItemBytes() {
        return (byte[])this.resultItemBytes.clone();
    }

    public long getStartTimeEpochMs() {
        return this.startTimeEpochMs;
    }

    public long getEndTimeEpochMs() {
        return this.endTimeEpochMs;
    }

    public boolean isClaimed() {
        return this.claimed;
    }

    public void setClaimed(boolean claimed) {
        this.claimed = claimed;
    }

    public long getRemainingTimeMs() {
        return Math.max(0L, this.endTimeEpochMs - System.currentTimeMillis());
    }

    public boolean isReady() {
        return System.currentTimeMillis() >= this.endTimeEpochMs;
    }

    public double getProgressRatio() {
        long total = this.endTimeEpochMs - this.startTimeEpochMs;
        if (total <= 0L) {
            return 1.0;
        }
        long elapsed = System.currentTimeMillis() - this.startTimeEpochMs;
        return Math.min(1.0, Math.max(0.0, (double)elapsed / (double)total));
    }

    public ItemStack getResultItem() {
        return ItemSerializer.fromBytes(this.resultItemBytes);
    }
}

