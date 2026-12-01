package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.badlogic.gdx.graphics.Color;

public class WinState extends MenuState {
    public WinState(GameStateManager states, Assets assets, int points) {
        super(states, assets, "You got out", points + " points", new Color(0.2f, 0.5f, 0.3f, 1f));
        addOption("Play again", () -> states.set(new PlayState(states, assets)));
        addOption("Main menu", () -> states.set(new MainMenuState(states, assets)));
    }

    @Override
    public boolean isOverlay() {
        return true;
    }
}
