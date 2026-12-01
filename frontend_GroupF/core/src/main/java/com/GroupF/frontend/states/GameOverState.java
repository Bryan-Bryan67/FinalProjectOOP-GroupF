package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.badlogic.gdx.graphics.Color;

public class GameOverState extends MenuState {
    public GameOverState(GameStateManager states, Assets assets, int points, int wave) {
        super(states, assets, "Game over", "Wave " + wave + "    " + points + " points", new Color(0.75f, 0.14f, 0.12f, 1f));
        addOption("Try again", () -> states.set(new PlayState(states, assets)));
        addOption("Main menu", () -> states.set(new MainMenuState(states, assets)));
    }

    @Override
    public boolean isOverlay() {
        return true;
    }
}
