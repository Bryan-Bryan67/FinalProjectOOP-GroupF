package com.GroupF.frontend.commands;

import com.GroupF.frontend.map.GameMap;
import com.GroupF.frontend.objects.player.Player;
import com.GroupF.frontend.systems.BulletManager;

public class MoveCommand implements Command {
    private float dx;
    private float dy;
    private boolean sprint;
    private float delta;
    private GameMap map;

    public MoveCommand() {}

    public void set(float dx, float dy, boolean sprint, float delta) {
        set(dx, dy, sprint, delta, null);
    }

    public void set(float dx, float dy, boolean sprint, float delta, GameMap map) {
        this.dx = dx;
        this.dy = dy;
        this.sprint = sprint;
        this.delta = delta;
        this.map = map;
    }

    @Override
    public void execute(Player player, BulletManager bulletManager) {
        if (player != null) {
            player.move(dx, dy, sprint, delta, map);
        }
    }
}
