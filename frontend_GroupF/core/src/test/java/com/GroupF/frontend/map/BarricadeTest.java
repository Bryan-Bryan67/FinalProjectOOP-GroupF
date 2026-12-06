package com.GroupF.frontend.map;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BarricadeTest {
    private Barricade barricade() {
        return new Barricade("Test door", Barricade.Kind.FRONT, 2, 3, 32f, null, null, null, null);
    }

    private void fill(Barricade b) {
        while (b.addPlank(1) != Barricade.Added.FULL) { }
    }

    @Test
    void startsEmptyAndDoesntBlock() {
        Barricade b = barricade();
        assertEquals(0, b.getPlanks());
        assertFalse(b.isUp());
        assertTrue(b.isDamaged(), "empty counts as something u can board up");
        assertFalse(b.hit(), "nothing to break yet");
    }

    @Test
    void boardingUpIsFreeButRepairsCount() {
        Barricade b = barricade();
        assertEquals(Barricade.Added.BUILT, b.addPlank(1));
        fill(b);
        assertEquals(Barricade.MAX_PLANKS, b.getPlanks());
        assertEquals(Barricade.Added.FULL, b.addPlank(1));
        b.hit();
        b.hit();
        assertTrue(b.wasBroken());
        assertEquals(Barricade.Added.REPAIRED, b.addPlank(-1));
        assertEquals(Barricade.Added.REPAIRED, b.addPlank(-1));
        assertFalse(b.wasBroken());
    }

    @Test
    void breaksOneByOneThenTellsListener() {
        Barricade b = barricade();
        fill(b);
        List<String> events = new ArrayList<>();
        b.setListener(new BarricadeListener() {
            @Override public void onPlankBroken(Barricade x) { events.add("broke"); }
            @Override public void onBarricadeDown(Barricade x) { events.add("down"); }
            @Override public void onPlankAdded(Barricade x) { events.add("added"); }
        });
        for (int i = 0; i < Barricade.MAX_PLANKS; i++) assertTrue(b.hit());
        assertFalse(b.isUp());
        assertEquals("down", events.get(events.size() - 1));
        assertEquals(Barricade.MAX_PLANKS, events.stream().filter("broke"::equals).count());
    }

    @Test
    void newPlankHammersTwiceAndBrokenOnesFlyOff() {
        Barricade b = barricade();
        int[] hammers = {0};
        b.setListener(new BarricadeListener() {
            @Override public void onHammer(Barricade x) { hammers[0]++; }
        });
        b.addPlank(1);
        for (int i = 0; i < 40; i++) b.update(1 / 60f);
        assertEquals(2, hammers[0]);
        b.hit();
        assertEquals(1, b.flyingCount());
        for (int i = 0; i < 90; i++) b.update(1 / 60f);
        assertEquals(0, b.flyingCount(), "flying plank goes away after a bit");
    }
}
