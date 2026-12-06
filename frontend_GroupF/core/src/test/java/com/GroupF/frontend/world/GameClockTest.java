package com.GroupF.frontend.world;

import com.badlogic.gdx.graphics.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameClockTest {
    private final Color light = new Color();

    @Test
    void startsAtFourPm() {
        GameClock clock = new GameClock();
        assertEquals("16:00", clock.getText());
        assertEquals(1, clock.getDay());
    }

    @Test
    void oneSecondIsOneMinute() {
        GameClock clock = new GameClock();
        clock.update(65f);
        assertEquals("17:05", clock.getText());
    }

    @Test
    void rollsOverToTheNextDay() {
        GameClock clock = new GameClock();
        clock.update(8f * 60f + 30f);
        assertEquals("00:30", clock.getText());
        assertEquals(2, clock.getDay());
    }

    @Test
    void darkAtMidnightBrightAtNoon() {
        GameClock clock = new GameClock();
        clock.update(8f * 60f);
        assertEquals(1f, clock.getDarkness(clock.getLight(light)), 0.0001f);
        clock.update(12f * 60f);
        assertEquals(0f, clock.getDarkness(clock.getLight(light)), 0.0001f);
    }
}
