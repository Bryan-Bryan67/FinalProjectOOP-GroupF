package com.GroupF.frontend;

import com.GroupF.frontend.states.GameStateManager;
import com.GroupF.frontend.states.MainMenuState;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.ScreenUtils;

/** Entry point. All behaviour lives in the current {@link com.GroupF.frontend.states.GameState}. */
public class Main extends ApplicationAdapter {
    private Assets assets;
    private GameStateManager states;

    @Override
    public void create() {
        assets = new Assets();
        states = new GameStateManager();
        states.set(new MainMenuState(states, assets));
    }

    @Override
    public void render() {
        // Clamp so a lag spike or window drag cannot teleport entities through walls.
        states.update(Math.min(Gdx.graphics.getDeltaTime(), 1 / 20f));
        ScreenUtils.clear(0.06f, 0.06f, 0.08f, 1f);
        states.render();
    }

    @Override
    public void resize(int width, int height) {
        // Minimising on Windows reports 0x0, which would break the viewports.
        if (width > 0 && height > 0) states.resize(width, height);
    }

    @Override
    public void dispose() {
        states.dispose();
        assets.dispose();
    }
}
