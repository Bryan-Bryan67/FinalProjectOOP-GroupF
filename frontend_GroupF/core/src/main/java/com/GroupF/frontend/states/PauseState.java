package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;

public class PauseState extends MenuState {
    public PauseState(GameStateManager states, Assets assets) {
        super(states, assets, "PAUSED", "", Color.WHITE);
        addOption("Resume", states::pop);
        addOption("Restart", () -> states.set(new PlayState(states, assets)));
        addOption("Main menu", () -> states.set(new MainMenuState(states, assets)));
    }

    @Override
    public void update(float delta) {
        if (pressed(Input.Keys.ESCAPE, Input.Keys.P)) {
            states.pop();
            return;
        }
        super.update(delta);
    }

    @Override
    public boolean isOverlay() {
        return true;
    }
}
