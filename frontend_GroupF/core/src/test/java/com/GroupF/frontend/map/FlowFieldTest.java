package com.GroupF.frontend.map;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FlowFieldTest {
    // 7x5 grid, '#' is a wall, tiles are 32 like the real map
    private static class Grid implements TileGrid {
        final String[] rows;

        Grid(String... rows) {
            this.rows = rows;
        }

        @Override public int getColumns() { return rows[0].length(); }
        @Override public int getRows() { return rows.length; }
        @Override public float getTileSize() { return 32f; }
        @Override public int tileAt(float world) { return (int) Math.floor(world / 32f); }

        char at(int x, int y) {
            if (x < 0 || y < 0 || x >= getColumns() || y >= getRows()) return '#';
            // row 0 in the array is the top, y = 0 is the bottom
            return rows[getRows() - 1 - y].charAt(x);
        }

        @Override public boolean isSolidTile(int x, int y) { return at(x, y) != '.'; }

        // 'b' is a barricade
        @Override
        public int pathCost(int x, int y) {
            char c = at(x, y);
            return c == '#' ? -1 : c == 'b' ? GameMap.BARRICADE_COST : 1;
        }
    }

    private static Rectangle at(int tileX, int tileY) {
        return new Rectangle(tileX * 32f + 4f, tileY * 32f + 4f, 24f, 24f);
    }

    @Test
    void walksAroundAWall() {
        Grid grid = new Grid(
            ".......",
            "...#...",
            "...#...",
            "...#...",
            ".......");
        FlowField field = new FlowField(grid);
        field.update(at(6, 2));
        // standing right next to the wall, so going right would walk into it
        Vector2 direction = field.direction(at(2, 2), new Vector2());
        assertTrue(Math.abs(direction.y) > 0.5f, "should go around the wall, got " + direction);
    }

    @Test
    void takesAShortDetourInsteadOfBreakingThru() {
        Grid grid = new Grid(
            ".......",
            "...b...",
            ".......");
        FlowField field = new FlowField(grid);
        field.update(at(6, 1));
        Vector2 direction = field.direction(at(2, 1), new Vector2());
        assertTrue(Math.abs(direction.y) > 0.5f, "should step around the barricade, got " + direction);
    }

    @Test
    void breaksThruWhenThereIsNoOtherWay() {
        Grid grid = new Grid(
            "###.###",
            "...b...",
            "###.###");
        FlowField field = new FlowField(grid);
        field.update(at(6, 1));
        Vector2 direction = field.direction(at(2, 1), new Vector2());
        assertTrue(direction.x > 0.9f, "has to go at the barricade, got " + direction);
    }

    @Test
    void goesStraightWhenTheWayIsClear() {
        Grid grid = new Grid(
            ".......",
            ".......",
            ".......");
        FlowField field = new FlowField(grid);
        field.update(at(6, 1));
        Vector2 direction = field.direction(at(1, 1), new Vector2());
        assertTrue(direction.x > 0.9f, "should head right, got " + direction);
    }
}
