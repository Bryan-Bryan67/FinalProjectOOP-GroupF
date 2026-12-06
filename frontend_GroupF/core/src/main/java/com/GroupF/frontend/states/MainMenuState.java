package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.hud.BestScores;
import com.GroupF.frontend.network.ScoreboardFacade;
import com.GroupF.frontend.systems.AssetManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;

// small menu on the left so the street stays visible
public class MainMenuState extends MenuState {
    private static final int WALKERS = 6;
    private static final float LEFT = 48f;
    private static final float TAB_WIDTH = 150f;
    private static final float TAB_HEIGHT = 28f;
    private static final float TAB_GAP = 6f;
    private static final Color DIM = new Color(0.7f, 0.76f, 0.71f, 1f);

    public MainMenuState(GameStateManager states, Assets assets) {
        super(states, assets, "", "", Color.WHITE);
        Gdx.app.log("Startup", "main menu ready");
        AssetManager.getInstance().playMusic("menu_music", true);
        addOption("Play", () -> states.set(new PlayState(states, assets)));
        addOption("Account", () -> states.push(new AccountState(states, assets)));
        addOption("Leaderboard", () -> states.push(new LeaderboardState(states, assets)));
        addOption("Controls", () -> states.push(new ControlsState(states, assets)));
        addOption("Options", () -> states.push(new OptionsState(states, assets)));
        addOption("Quit", () -> Gdx.app.exit());
    }

    @Override
    protected Rectangle button(int i) {
        float top = ui.getWorldHeight() * 0.6f;
        return new Rectangle(LEFT, top - i * (TAB_HEIGHT + TAB_GAP), TAB_WIDTH, TAB_HEIGHT);
    }

    @Override
    protected void drawButton(String label, Rectangle b, boolean on) {
        // selected one slides out a bit
        float slide = on ? 6f : 0f;
        (on ? assets.tabOn : assets.tab).draw(assets.batch, b.x + slide, b.y, b.width, b.height);
        assets.text(label, b.x + slide + 16f, b.y + 21f, 2f, on ? Color.WHITE : DIM, Align.left);
        if (on) {
            float nudge = 2f * MathUtils.sin(getTime() * 6f);
            assets.batch.draw(assets.ui.findRegion("icon_go"), b.x + b.width - 26f + slide + nudge, b.y + 4f, 20f, 20f);
        }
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
        // darker on the left so the menu is easy to read
        assets.batch.draw(assets.ui.findRegion("fade_left"), 0f, 0f, 300f, height);
        TextureRegion post = assets.ui.findRegion("post");
        assets.batch.draw(post, LEFT - 16f, 0f, 8f, button(0).y + TAB_HEIGHT + 8f);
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

    @Override
    protected void drawTitle(float width, float height) {
        TextureRegion logo = assets.ui.findRegion("logo");
        float w = logo.getRegionWidth() * 1.3f;
        float h = logo.getRegionHeight() * 1.3f;
        // makes the sign swing a bit
        float angle = MathUtils.sin(getTime() * 1.1f) * 0.5f;
        assets.batch.draw(logo, LEFT - 20f, height - h - 28f, w / 2f, h, w, h, 1f, 1f, angle);

        // who is logged in, scores only save when u are
        ScoreboardFacade facade = ScoreboardFacade.getInstance();
        String accountLabel = facade.isLoggedIn()
            ? "Account: " + facade.getCurrentUsername()
            : "Guest (log in under Account to save scores)";
        Color accountColor = facade.isLoggedIn() ? new Color(0.75f, 0.95f, 0.78f, 1f) : new Color(0.95f, 0.85f, 0.65f, 1f);
        assets.text(accountLabel, LEFT - 20f, height - h - 40f, 1f, accountColor, Align.left);
    }

    @Override
    protected void drawHelp(float width, float height) {
        BestScores best = assets.bestScores;
        float y = button(getOptionCount() - 1).y - 18f;
        if (best.hasPlayed()) {
            assets.text("Best " + best.getPoints() + "  wave " + best.getWave() + (best.getWins() > 0 ? "  got out " + best.getWins() + "x" : ""),
                LEFT, y, 1f, Color.LIGHT_GRAY, Align.left);
        }
        assets.text("W/S or arrows, Enter to select", LEFT - 20f, 22f, 1f, Color.GRAY, Align.left);
    }
}
