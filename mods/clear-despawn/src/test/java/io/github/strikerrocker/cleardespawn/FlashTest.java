package io.github.strikerrocker.cleardespawn;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class FlashTest {
    private static int blinks(int fromAge, int toAge, boolean urgent) {
        int n = 0;
        boolean last = false;
        for (int age = fromAge; age < toAge; age++) {
            boolean h = Flash.hidden(age, 6000, 20, urgent);
            if (h && !last) n++;
            last = h;
        }
        return n;
    }

    @Test
    void alwaysVisibleBeforeTheWarningWindow() {
        for (int age = 0; age < 5600; age++) assertFalse(Flash.hidden(age, 6000, 20, true), "age " + age);
    }

    @Test
    void blinksOnceASecondWhenUrgentIsOff() {
        // 20 full seconds, plus the single hidden tick that opens the window
        assertEquals(21, blinks(5600, 6000, false));
    }

    @Test
    void blinksFasterNearTheEndWhenUrgentIsOn() {
        assertTrue(blinks(5900, 6000, true) > 2 * blinks(5600, 5700, true));
    }

    @Test
    void survivesItemsOlderThanTheConfiguredTime() {
        assertDoesNotThrow(() -> Flash.hidden(9000, 6000, 20, true));
    }
}
