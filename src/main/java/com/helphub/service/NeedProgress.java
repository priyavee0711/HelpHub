package com.helphub.service;

/**
 * The numbers behind the Need Fulfilment Tracker for ONE need.
 *
 * Money, items and volunteers are tracked SEPARATELY (never merged into one percentage).
 * "Received" only includes RECEIVED / CONFIRMED records. "Pending" is PLEDGED / REGISTERED
 * records that are still waiting for the organisation. Pending is never counted as received.
 */
public class NeedProgress {
    private final String itemName;
    private final long moneyRequired, moneyReceived, moneyPending;
    private final long itemRequired, itemReceived, itemPending;
    private final long volRequired, volConfirmed, volPending;

    public NeedProgress(String itemName,
                        long moneyRequired, long moneyReceived, long moneyPending,
                        long itemRequired, long itemReceived, long itemPending,
                        long volRequired, long volConfirmed, long volPending) {
        this.itemName = itemName;
        this.moneyRequired = moneyRequired;
        this.moneyReceived = moneyReceived;
        this.moneyPending = moneyPending;
        this.itemRequired = itemRequired;
        this.itemReceived = itemReceived;
        this.itemPending = itemPending;
        this.volRequired = volRequired;
        this.volConfirmed = volConfirmed;
        this.volPending = volPending;
    }

    // ----- helpers -----
    private static long remaining(long required, long received) { return Math.max(0, required - received); }

    /** Whole-number percentage of "received" vs "required", capped at 100. */
    static int percent(long received, long required) {
        if (required <= 0) return 0;
        return (int) Math.min(100, received * 100 / required);
    }

    /** Extra bar length for pending items, so received + pending never goes past 100%. */
    static int pendingPercent(long received, long pending, long required) {
        if (required <= 0) return 0;
        int extra = (int) Math.min(100, pending * 100 / required);
        return Math.max(0, Math.min(extra, 100 - percent(received, required)));
    }

    // ----- money -----
    public boolean isMoneyTracked() { return moneyRequired > 0; }
    public long getMoneyRequired() { return moneyRequired; }
    public long getMoneyReceived() { return moneyReceived; }
    public long getMoneyPending() { return moneyPending; }
    public long getMoneyRemaining() { return remaining(moneyRequired, moneyReceived); }
    public int getMoneyPercent() { return percent(moneyReceived, moneyRequired); }
    public int getMoneyPendingPercent() { return pendingPercent(moneyReceived, moneyPending, moneyRequired); }

    // ----- physical items -----
    public boolean isItemTracked() { return itemRequired > 0; }
    public String getItemName() { return itemName == null || itemName.isBlank() ? "items" : itemName; }
    public long getItemRequired() { return itemRequired; }
    public long getItemReceived() { return itemReceived; }
    public long getItemPending() { return itemPending; }
    public long getItemRemaining() { return remaining(itemRequired, itemReceived); }
    public int getItemPercent() { return percent(itemReceived, itemRequired); }
    public int getItemPendingPercent() { return pendingPercent(itemReceived, itemPending, itemRequired); }

    // ----- volunteers -----
    public boolean isVolunteerTracked() { return volRequired > 0; }
    public long getVolRequired() { return volRequired; }
    public long getVolConfirmed() { return volConfirmed; }
    public long getVolPending() { return volPending; }
    public long getVolRemaining() { return remaining(volRequired, volConfirmed); }
    public int getVolPercent() { return percent(volConfirmed, volRequired); }
    public int getVolPendingPercent() { return pendingPercent(volConfirmed, volPending, volRequired); }

    /** Fulfilled = every kind of help that was requested has reached its target (received only). */
    public boolean isFulfilled() {
        boolean any = isMoneyTracked() || isItemTracked() || isVolunteerTracked();
        return any
                && (!isMoneyTracked() || getMoneyRemaining() == 0)
                && (!isItemTracked() || getItemRemaining() == 0)
                && (!isVolunteerTracked() || getVolRemaining() == 0);
    }
}
