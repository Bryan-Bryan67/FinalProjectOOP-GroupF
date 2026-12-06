package com.GroupF.frontend.states;

import com.GroupF.frontend.objects.player.Player;

public class SprintingState implements PlayerState {
    @Override
    public void update(Player player, float delta, boolean isMoving, boolean sprintRequested) {
        if (!isMoving || !sprintRequested) {
            player.setState(new NormalState());
            return;
        }

        // Consume stamina while sprinting
        player.consumeStamina(delta);
    }

    @Override
    public float getSpeedMultiplier(Player player) {
        // PDF specifies: "Left-Shift for sprinting having 1.5x the speed of walking"
        return 1.5f;
    }

    @Override
    public String getStateName() {
        return "SPRINTING";
    }
}
