package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.badlogic.gdx.graphics.Color;

public class GameOverState extends MenuState {
    public GameOverState(GameStateManager states, Assets assets, int points, int wave) {
        super(states, assets, "Game over", result(assets, points, wave), new Color(0.75f, 0.14f, 0.12f, 1f));
        addOption("Try again", () -> states.set(new PlayState(states, assets)));
        addOption("Main menu", () -> states.set(new MainMenuState(states, assets)));
    }

    private static String result(Assets assets, int points, int wave) {
        boolean newBest = assets.bestScores.record(points, wave, false);
        return "Wave " + wave + "    " + points + " points" + (newBest ? "  new best!" : "");
    }

    @Override
    public boolean isOverlay() {
        return true;
    }
}
