package com.GroupF.frontend.input;

// reads the keyboard, tests use a fake one
public interface KeyReader {
    boolean isKeyPressed(int key);

    boolean isKeyJustPressed(int key);

    boolean isMouseLeftPressed();
}
