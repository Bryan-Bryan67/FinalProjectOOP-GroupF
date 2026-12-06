package com.GroupF.frontend.settings;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

// turns a ttf into the two ui fonts: one with a drop shadow, one without (for text on paper)
public final class FontLoader {
    private FontLoader() { }

    // null if the file is missing or freetype cant read it, then the pixel font stays
    public static BitmapFont[] load(FontChoice choice) {
        if (choice.file == null || !Gdx.files.internal(choice.file).exists()) return null;
        FreeTypeFontGenerator generator = null;
        try {
            generator = new FreeTypeFontGenerator(Gdx.files.internal(choice.file));
            BitmapFont shadowed = generator.generateFont(parameters(choice, true));
            BitmapFont flat = generator.generateFont(parameters(choice, false));
            shadowed.setUseIntegerPositions(true);
            flat.setUseIntegerPositions(true);
            return new BitmapFont[]{shadowed, flat};
        } catch (RuntimeException e) {
            Gdx.app.error("Fonts", "Couldnt load " + choice.file, e);
            return null;
        } finally {
            if (generator != null) generator.dispose();
        }
    }

    private static FreeTypeFontGenerator.FreeTypeFontParameter parameters(FontChoice choice, boolean shadow) {
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = choice.size;
        // pixel fonts look blurry with anything else
        p.minFilter = Texture.TextureFilter.Nearest;
        p.magFilter = Texture.TextureFilter.Nearest;
        p.mono = true;
        p.hinting = FreeTypeFontGenerator.Hinting.None;
        if (shadow) {
            p.shadowOffsetX = 1;
            p.shadowOffsetY = 1;
            p.shadowColor = new Color(0f, 0f, 0f, 0.85f);
        }
        return p;
    }
}
