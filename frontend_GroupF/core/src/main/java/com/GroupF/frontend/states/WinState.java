package com.GroupF.frontend.states;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.network.ScoreboardFacade;
import com.GroupF.frontend.waves.WaveFactory;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;

public class WinState extends MenuState {
    private static final Color OK_COLOR = new Color(0.18f, 0.52f, 0.26f, 1f);
    private static final Color WARN_COLOR = new Color(0.55f, 0.38f, 0.16f, 1f);
    private static final Color ERR_COLOR = new Color(0.75f, 0.14f, 0.12f, 1f);

    private String saveStatus;
    private Color saveColor;

    public WinState(GameStateManager states, Assets assets, int points) {
        super(states, assets, "You got out", result(assets, points), new Color(0.2f, 0.5f, 0.3f, 1f));
        addOption("Play again", () -> states.set(new PlayState(states, assets)));
        addOption("Leaderboard", () -> states.push(new LeaderboardState(states, assets)));
        addOption("Main menu", () -> states.set(new MainMenuState(states, assets)));

        ScoreboardFacade facade = ScoreboardFacade.getInstance();
        if (facade.isLoggedIn()) {
            String user = facade.getCurrentUsername();
            saveStatus = "Saving score for " + user + "...";
            saveColor = WARN_COLOR;
            facade.submitScore(user, points,
                saved -> {
                    saveStatus = "Score saved for " + user;
                    saveColor = OK_COLOR;
                },
                err -> {
                    saveStatus = "Save failed: " + err;
                    saveColor = ERR_COLOR;
                });
        } else {
            saveStatus = "Not logged in - score not saved";
            saveColor = WARN_COLOR;
        }
    }

    @Override
    protected void drawTitle(float width, float height) {
        super.drawTitle(width, height);
        if (saveStatus != null && !saveStatus.isEmpty()) {
            assets.text(assets.flatFont, saveStatus, width / 2f, height * 0.57f, 1.35f, saveColor, Align.center);
        }
    }

    private static String result(Assets assets, int points) {
        boolean newBest = assets.bestScores.record(points, WaveFactory.FINAL_WAVE, true);
        return points + " points" + (newBest ? "  new best!" : "");
    }

    @Override
    public boolean isOverlay() {
        return true;
    }
}
