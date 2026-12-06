package com.GroupF.frontend.hud;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CountersTest {
    @Test
    void pointsListenerGetsCurrentValueThenChanges() {
        PointsCounter points = new PointsCounter();
        points.add(50);
        List<Integer> seen = new ArrayList<>();
        points.addListener(seen::add);
        points.add(100);
        assertEquals(List.of(50, 150), seen);
    }

    @Test
    void materialsListenerSeesEveryType() {
        MaterialsCounter materials = new MaterialsCounter();
        List<String> seen = new ArrayList<>();
        materials.addListener((type, count) -> seen.add(type + "=" + count));
        assertEquals(MaterialType.values().length, seen.size());
        materials.add(MaterialType.WOOD, 3);
        assertEquals("WOOD=3", seen.get(seen.size() - 1));
    }

    @Test
    void materialsCantGoNegative() {
        MaterialsCounter materials = new MaterialsCounter();
        assertThrows(IllegalArgumentException.class, () -> materials.set(MaterialType.METAL, -1));
    }
}
