package com.GroupF.frontend.map;

public class Light {
    public final float x;
    public final float y;
    public final float radius;
    private Building room;

    Light(float x, float y, float radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    void setRoom(Building room) {
        this.room = room;
    }

    // indoor lights only show when the roof is gone, else they glow thru it
    public float getVisibility() {
        return room == null ? 1f : 1f - room.getAlpha();
    }
}
