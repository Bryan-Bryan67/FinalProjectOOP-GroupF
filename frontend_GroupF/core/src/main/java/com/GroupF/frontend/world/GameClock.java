package com.GroupF.frontend.world;

import com.badlogic.gdx.graphics.Color;

// 1 sec irl = 1 min in game, so 1 min irl = 1 hour in game
public class GameClock {
    private static final float MINUTES_PER_SECOND = 1f;
    private static final float START_HOUR = 16f;
    private static final float DAY = 24f * 60f;

    // light color for each hour, blends in between
    private static final float[] HOURS = {0f, 4.5f, 5.75f, 7f, 16f, 17.5f, 18.5f, 19.5f, 24f};
    private static final Color NIGHT = new Color(0.32f, 0.34f, 0.48f, 1f);
    private static final Color[] COLORS = {
        NIGHT, NIGHT, new Color(0.66f, 0.54f, 0.54f, 1f), new Color(1f, 0.98f, 0.94f, 1f),
        new Color(1f, 0.95f, 0.86f, 1f), new Color(0.95f, 0.7f, 0.5f, 1f), new Color(0.52f, 0.42f, 0.5f, 1f),
        NIGHT, NIGHT
    };

    private float minutes = START_HOUR * 60f;

    public void update(float delta) {
        minutes += delta * MINUTES_PER_SECOND;
    }

    public int getDay() {
        return (int) (minutes / DAY) + 1;
    }

    public float getHour() {
        return minutes % DAY / 60f;
    }

    public String getText() {
        int today = (int) (minutes % DAY);
        return String.format("%02d:%02d", today / 60, today % 60);
    }

    public Color getLight(Color out) {
        float hour = getHour();
        int i = 1;
        while (i < HOURS.length - 1 && hour > HOURS[i]) i++;
        float t = (hour - HOURS[i - 1]) / (HOURS[i] - HOURS[i - 1]);
        return out.set(COLORS[i - 1]).lerp(COLORS[i], t);
    }

    // 0 = day, 1 = night
    public float getDarkness(Color light) {
        return Math.max(0f, Math.min(1f, (0.95f - light.g) / 0.5f));
    }
}
