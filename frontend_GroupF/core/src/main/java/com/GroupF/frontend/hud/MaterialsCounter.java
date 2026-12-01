package com.GroupF.frontend.hud;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Observer Pattern subject for material counts. Alia's Inventory should write its counts here. */
public class MaterialsCounter {
    private final Map<MaterialType, Integer> counts = new EnumMap<>(MaterialType.class);
    private final List<MaterialsListener> listeners = new ArrayList<>();

    public void addListener(MaterialsListener listener) {
        listeners.add(listener);
        for (MaterialType type : MaterialType.values()) listener.onMaterialChanged(type, get(type));
    }

    public int get(MaterialType type) {
        return counts.getOrDefault(type, 0);
    }

    public void set(MaterialType type, int count) {
        if (count < 0) throw new IllegalArgumentException(type + " cannot be negative");
        counts.put(type, count);
        for (MaterialsListener l : listeners) l.onMaterialChanged(type, count);
    }

    public void add(MaterialType type, int amount) {
        set(type, get(type) + amount);
    }
}
