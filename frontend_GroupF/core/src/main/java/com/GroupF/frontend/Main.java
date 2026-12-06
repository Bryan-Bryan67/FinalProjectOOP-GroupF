package com.GroupF.frontend;

import com.GroupF.frontend.states.GameStateManager;
import com.GroupF.frontend.states.MainMenuState;
import com.GroupF.frontend.systems.AssetManager;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.ScreenUtils;

public class Main extends ApplicationAdapter {
    private Assets assets;
    private GameStateManager states;

    @Override
    public void create() {
        assets = new Assets();
        AssetManager.getInstance().init();
        states = new GameStateManager();
        states.set(new MainMenuState(states, assets));
    }

    @Override
    public void render() {
        // cap delta so lag doesnt break the movement
        states.update(Math.min(Gdx.graphics.getDeltaTime(), 1 / 20f));
        ScreenUtils.clear(0.06f, 0.06f, 0.08f, 1f);
        states.render();
    }

    @Override
    public void resize(int width, int height) {
        // size is 0 when the window is minimized
        if (width > 0 && height > 0) states.resize(width, height);
    }

    @Override
    public void dispose() {
        states.dispose();
        assets.dispose();
        AssetManager.getInstance().dispose();
    }
}
