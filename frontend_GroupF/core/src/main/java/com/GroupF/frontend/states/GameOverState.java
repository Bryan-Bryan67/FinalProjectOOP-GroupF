package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.badlogic.gdx.graphics.Color;

public class GameOverState extends MenuState {
    public GameOverState(GameStateManager states, Assets assets, int points, int wave) {
        super(states, assets, "GAME OVER", "Reached wave " + wave + "    Points: " + points, Color.SCARLET);
        addOption("Try again", () -> states.set(new PlayState(states, assets)));
        addOption("Main menu", () -> states.set(new MainMenuState(states, assets)));
    }

    @Override
    public boolean isOverlay() {
        return true;
    }
}
