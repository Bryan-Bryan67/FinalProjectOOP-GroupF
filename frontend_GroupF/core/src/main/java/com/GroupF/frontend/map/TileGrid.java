package com.GroupF.frontend.map;

// the part of the map FlowField needs, so it can be tested without loading the tmx
public interface TileGrid {
    int getColumns();

    int getRows();

    float getTileSize();

    boolean isSolidTile(int x, int y);

    // how hard a tile is to walk thru for pathfinding, -1 = wall
    // barricades cost more so zombies go around if its short, else they break thru
    int pathCost(int x, int y);

    int tileAt(float world);
}
