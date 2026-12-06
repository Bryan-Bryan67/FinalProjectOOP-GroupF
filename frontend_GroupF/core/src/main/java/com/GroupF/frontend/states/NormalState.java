package com.GroupF.frontend.states;

import com.GroupF.frontend.objects.player.Player;

public class NormalState implements PlayerState {
    @Override
    public void update(Player player, float delta, boolean isMoving, boolean sprintRequested) {
        // Regenerate stamina when not sprinting
        player.regenerateStamina(delta);

        // Transition to sprinting if requested and moving
        if (isMoving && sprintRequested) {
            player.setState(new SprintingState());
        }
    }

    @Override
    public float getSpeedMultiplier(Player player) {
        return 1.0f;
    }

    @Override
    public String getStateName() {
        return "NORMAL";
    }
}
