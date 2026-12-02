package com.GroupF.frontend.map;

// the part of the map FlowField needs, so it can be tested without loading the tmx
public interface TileGrid {
    int getColumns();

    int getRows();

    float getTileSize();

    boolean isSolidTile(int x, int y);

    int tileAt(float world);
}
