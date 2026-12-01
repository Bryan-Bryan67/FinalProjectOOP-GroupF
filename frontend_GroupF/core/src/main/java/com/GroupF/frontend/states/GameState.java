package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/** State Pattern: one screen of the game. */
public abstract class GameState {
    protected final GameStateManager states;
    protected final Assets assets;
    protected final Viewport ui = new ExtendViewport(640, 480);

    protected GameState(GameStateManager states, Assets assets) {
        this.states = states;
        this.assets = assets;
    }

    public abstract void update(float delta);

    public abstract void render();

    /** True if the state underneath should be drawn first, as with the pause menu. */
    public boolean isOverlay() {
        return false;
    }

    public void resize(int width, int height) {
        ui.update(width, height, true);
    }

    public void dispose() { }

    protected void applyUi() {
        ui.apply();
        assets.batch.setProjectionMatrix(ui.getCamera().combined);
        assets.shapes.setProjectionMatrix(ui.getCamera().combined);
    }
}
