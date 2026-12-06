package com.GroupF.frontend.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class GdxKeyReader implements KeyReader {
    @Override public boolean isKeyPressed(int key) { return Gdx.input.isKeyPressed(key); }
    @Override public boolean isKeyJustPressed(int key) { return Gdx.input.isKeyJustPressed(key); }
    @Override public boolean isMouseLeftPressed() { return Gdx.input.isButtonPressed(Input.Buttons.LEFT); }
}
