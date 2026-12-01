package com.GroupF.frontend.states;

import com.badlogic.gdx.Gdx;

import java.util.ArrayList;
import java.util.List;

/** Stack of states; only the top one updates. Changes wait until the current update has finished. */
public class GameStateManager {
    private final List<GameState> stack = new ArrayList<>();
    private final List<Runnable> pending = new ArrayList<>();

    /** Replaces everything on the stack. */
    public void set(GameState state) {
        pending.add(() -> {
            dispose();
            add(state);
        });
    }

    public void push(GameState state) {
        pending.add(() -> add(state));
    }

    public void pop() {
        pending.add(() -> stack.remove(stack.size() - 1).dispose());
    }

    private void add(GameState state) {
        stack.add(state);
        state.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    public void update(float delta) {
        if (!stack.isEmpty()) stack.get(stack.size() - 1).update(delta);
        for (Runnable change : pending) change.run();
        pending.clear();
    }

    public void render() {
        int first = stack.size() - 1;
        while (first > 0 && stack.get(first).isOverlay()) first--;
        for (int i = Math.max(0, first); i < stack.size(); i++) stack.get(i).render();
    }

    public void resize(int width, int height) {
        for (GameState state : stack) state.resize(width, height);
    }

    public void dispose() {
        for (GameState state : stack) state.dispose();
        stack.clear();
    }
}
