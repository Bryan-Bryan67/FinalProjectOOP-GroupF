package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.network.ScoreboardFacade;
import com.GroupF.frontend.systems.AssetManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;

public class MainMenuState extends MenuState {
    private static final int WALKERS = 6;

    public MainMenuState(GameStateManager states, Assets assets) {
        super(states, assets, "", "", Color.WHITE);
        AssetManager.getInstance().playMusic("menu_music", true);
        addOption("Play", () -> states.set(new PlayState(states, assets)));
        addOption("Account", () -> states.push(new AccountState(states, assets)));
        addOption("Leaderboard", () -> states.push(new LeaderboardState(states, assets)));
        addOption("Quit", () -> Gdx.app.exit());
    }

    @Override
    protected void drawBackground(float width, float height) {
        // fills the window without stretching the image
        float scale = Math.max(width / assets.title.getWidth(), height / assets.title.getHeight());
        float w = assets.title.getWidth() * scale;
        float h = assets.title.getHeight() * scale;
        assets.batch.draw(assets.title, (width - w) / 2f, (height - h) / 2f, w, h);
        drawWalkers(width, height);
        assets.batch.draw(assets.vignette, 0f, 0f, width, height);
        drawPosts(width, height);
    }

    // zombies walking by, closer ones are bigger and faster
    private void drawWalkers(float width, float height) {
        for (int i = 0; i < WALKERS; i++) {
            float near = i / (float) WALKERS;
            float w = 22f * (1f + near * 2f);
            float h = 40f * (1f + near * 2f);
            float travelled = getTime() * (9f + near * 16f) + i * 173f;
            boolean left = i % 2 == 1;
            float x = travelled % (width + w * 2f) - w;
            if (left) x = width - x - w;
            TextureRegion frame = assets.ui.findRegion((int) (getTime() * 2.5f + i * 0.4f) % 2 == 0 ? "walker1" : "walker2");
            assets.batch.draw(frame, left ? x + w : x, height * (0.2f - near * 0.19f), left ? -w : w, h);
        }
    }

    private void drawPosts(float width, float height) {
        TextureRegion post = assets.ui.findRegion("post");
        float top = height * 0.72f;
        for (float x : new float[]{width / 2f - 96f, width / 2f + 84f}) assets.batch.draw(post, x, 0f, 12f, top);
    }

    @Override
    protected void drawTitle(float width, float height) {
        TextureRegion logo = assets.ui.findRegion("logo");
        float w = logo.getRegionWidth() * 2f;
        float h = logo.getRegionHeight() * 2f;
        // makes the sign swing a bit
        float angle = MathUtils.sin(getTime() * 1.1f) * 0.8f;
        assets.batch.draw(logo, (width - w) / 2f, height * 0.6f, w / 2f, h, w, h, 1f, 1f, angle);

        ScoreboardFacade facade = ScoreboardFacade.getInstance();
        String accountLabel = facade.isLoggedIn()
            ? "Account: " + facade.getCurrentUsername()
            : "Guest (log in under Account to save scores)";
        Color accountColor = facade.isLoggedIn() ? new Color(0.75f, 0.95f, 0.78f, 1f) : new Color(0.95f, 0.85f, 0.65f, 1f);
        assets.text(accountLabel, width / 2f, height * 0.57f, 1.3f, accountColor, Align.center);
    }
}
