package net.vinh.hatred.api.ability;

public interface AbilityTimeline {
    void atTick(long tick, Runnable action, KeyframePolicy policy);

    void reverseTo(long tick);
    void skipTo(long tick);

    default void atTick(long tick, Runnable action) {
        atTick(tick, action, KeyframePolicy.ONCE);
    }

    enum KeyframePolicy {
        ONCE,
        REPEATABLE
    }
}
