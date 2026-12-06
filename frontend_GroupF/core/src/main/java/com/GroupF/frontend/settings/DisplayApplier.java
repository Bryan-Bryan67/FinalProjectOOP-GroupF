package com.GroupF.frontend.settings;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;

// puts the settings on the actual window
public final class DisplayApplier {
    private DisplayApplier() { }

    // the launcher already opens a normal 640x480 window with vsync, so on a first run there is nothing to do
    public static void applyAtStartup(GraphicsSettings settings) {
        boolean defaultWindow = settings.getDisplay() == GraphicsSettings.Display.WINDOWED
            && settings.getWidth() == Gdx.graphics.getWidth() && settings.getHeight() == Gdx.graphics.getHeight();
        if (defaultWindow && settings.isVsync() && settings.getFpsLimit() == 60) {
            Gdx.app.log("Startup", "default window, not changing it");
            return;
        }
        Gdx.app.log("Startup", "applying saved window settings " + settings.getWidth() + "x" + settings.getHeight() + " " + settings.getDisplay());
        apply(settings);
    }

    public static void apply(GraphicsSettings settings) {
        Graphics graphics = Gdx.graphics;
        Graphics.DisplayMode monitor = monitor();
        if (monitor == null) {
            // no monitor reported, fullscreen and borderless cant work so just resize the window
            Gdx.app.error("Display", "no monitor found, only changing the window size");
            graphics.setWindowedMode(settings.getWidth(), settings.getHeight());
            graphics.setVSync(settings.isVsync());
            graphics.setForegroundFPS(settings.getFpsLimit());
            return;
        }
        switch (settings.getDisplay()) {
            case FULLSCREEN:
                graphics.setFullscreenMode(closestMode(settings.getWidth(), settings.getHeight(), monitor));
                break;
            case BORDERLESS:
                graphics.setUndecorated(true);
                graphics.setWindowedMode(monitor.width, monitor.height);
                break;
            default:
                // only flip the border back on if it was off, changing it for nothing can upset some drivers
                if (settings.getDisplay() != GraphicsSettings.Display.BORDERLESS && graphics.isFullscreen()) graphics.setUndecorated(false);
                graphics.setWindowedMode(Math.min(settings.getWidth(), monitor.width), Math.min(settings.getHeight(), monitor.height));
                break;
        }
        graphics.setVSync(settings.isVsync());
        graphics.setForegroundFPS(settings.getFpsLimit());
    }

    // biggest resolution in the list that still fits this monitor
    public static int maxResolutionIndex() {
        Graphics.DisplayMode monitor = monitor();
        if (monitor == null) return GraphicsSettings.RESOLUTIONS.length - 1;
        int best = 0;
        for (int i = 0; i < GraphicsSettings.RESOLUTIONS.length; i++) {
            if (GraphicsSettings.RESOLUTIONS[i][0] <= monitor.width && GraphicsSettings.RESOLUTIONS[i][1] <= monitor.height) best = i;
        }
        return best;
    }

    // null when windows says there is no monitor (some drivers, screen off, virtual displays)
    private static Graphics.DisplayMode monitor() {
        try {
            return Gdx.graphics.getDisplayMode();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static Graphics.DisplayMode closestMode(int width, int height, Graphics.DisplayMode fallback) {
        Graphics.DisplayMode best = fallback;
        for (Graphics.DisplayMode mode : Gdx.graphics.getDisplayModes()) {
            if (mode.width == width && mode.height == height && (best == fallback || mode.refreshRate > best.refreshRate)) best = mode;
        }
        return best;
    }
}
