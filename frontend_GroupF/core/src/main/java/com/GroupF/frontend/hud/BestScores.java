package com.GroupF.frontend.hud;

// best points and wave across runs, plus how many times u got out
public class BestScores {
    private static final String POINTS = "best_points";
    private static final String WAVE = "best_wave";
    private static final String WINS = "wins";

    private final ScoreStore store;

    public BestScores(ScoreStore store) {
        this.store = store;
    }

    // true if these points beat the old best
    public boolean record(int points, int wave, boolean won) {
        boolean newBest = points > getPoints();
        if (newBest) store.putInt(POINTS, points);
        if (wave > getWave()) store.putInt(WAVE, wave);
        if (won) store.putInt(WINS, getWins() + 1);
        store.flush();
        return newBest;
    }

    public boolean hasPlayed() { return getWave() > 0; }
    public int getPoints() { return store.getInt(POINTS); }
    public int getWave() { return store.getInt(WAVE); }
    public int getWins() { return store.getInt(WINS); }
}
