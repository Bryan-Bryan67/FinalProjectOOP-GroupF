package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;

public class MainMenuState extends MenuState {
    public MainMenuState(GameStateManager states, Assets assets) {
        super(states, assets, "MARGUNDEAD", "Survive Margonda. Reach extraction.", Color.SCARLET);
        addOption("Play", () -> states.set(new PlayState(states, assets)));
        addOption("Quit", () -> Gdx.app.exit());
    }
}
