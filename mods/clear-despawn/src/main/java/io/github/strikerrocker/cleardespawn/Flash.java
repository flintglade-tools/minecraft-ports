package io.github.strikerrocker.cleardespawn;

/** The blink pattern: which ticks an item is hidden on as it nears despawning. */
public final class Flash {
    private Flash() {}

    public static boolean hidden(int age, int despawnTime, int flashStartSeconds, boolean urgent) {
        int remaining = despawnTime - age;
        if (remaining > 20 * flashStartSeconds) {
            return false;
        }
        if (urgent) {
            int period = Math.max(2, remaining / 20);
            return remaining % period < 0.5f * period;
        }
        return remaining % 20 < 10;
    }
}
