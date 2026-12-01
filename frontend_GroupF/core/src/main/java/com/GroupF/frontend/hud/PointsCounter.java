package com.GroupF.frontend.hud;

import java.util.ArrayList;
import java.util.List;

/** Observer Pattern subject for the score. Player.addScore should call add. */
public class PointsCounter {
    private final List<PointsListener> listeners = new ArrayList<>();
    private int points;

    public void addListener(PointsListener listener) {
        listeners.add(listener);
        listener.onPointsChanged(points);
    }

    public void add(int amount) {
        points += amount;
        for (PointsListener l : listeners) l.onPointsChanged(points);
    }

    public int getPoints() { return points; }
}
