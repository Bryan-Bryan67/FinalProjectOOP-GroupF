package com.GroupF.frontend.map;

import com.GroupF.frontend.Assets;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;

// roof disappears when u go inside, sign and note text come from the map file
public class Building extends Prop {
    private static final float SIGN_Y = 44f;
    private static final float SIGN_HEIGHT = 22f;
    private static final float SIGN_LETTER = 12f;
    private static final float NOTE_HEIGHT = 16f;
    private static final float NOTE_LETTER = 8f;

    private final BitmapFont font;
    private final BitmapFont tinyFont;
    private final TextureRegion shade;
    private final String sign;
    private final Color signColor;
    private final NinePatch signBoard;
    private final String note;
    private final String noteStyle;
    private final float noteX;
    private final NinePatch noteBoard;
    private final boolean enterable;
    private boolean playerInside;

    Building(TextureRegion sprite, Rectangle footprint, MapProperties properties, Assets assets) {
        super(sprite, footprint, false);
        TextureAtlas atlas = assets.world;
        font = assets.font;
        tinyFont = assets.tinyFont;
        shade = atlas.findRegion("shade_side");
        enterable = properties.get("enterable", false, Boolean.class);
        sign = properties.get("sign", "", String.class);
        signColor = Color.valueOf(properties.get("sign_color", "444444", String.class));
        signBoard = board(atlas, "sign_" + properties.get("sign_style", "tin", String.class));
        note = properties.get("note", "", String.class);
        noteStyle = properties.get("note_style", "paper", String.class);
        noteX = footprint.x + properties.get("note_x", 0, Integer.class) * GameMap.SCALE;
        // paint has no board, its straight on the wall
        noteBoard = noteStyle.equals("paint") ? null : board(atlas, "note_" + noteStyle);
    }

    private static NinePatch board(TextureAtlas atlas, String name) {
        NinePatch patch = atlas.createPatch(name);
        if (patch == null) throw new IllegalStateException("No sprite called " + name);
        patch.scale(GameMap.SCALE, GameMap.SCALE);
        return patch;
    }

    @Override
    void update(float delta, Rectangle player) {
        playerInside = contains(player);
        super.update(delta, player);
    }

    float getAlpha() {
        return alpha;
    }

    boolean contains(Rectangle player) {
        return enterable && footprint.contains(player.x + player.width / 2f, player.y + player.height / 2f);
    }

    @Override
    protected float targetAlpha(boolean covering) {
        return playerInside ? 0f : super.targetAlpha(covering);
    }

    @Override
    void drawShadow(SpriteBatch batch, TextureRegion flat, TextureRegion round) {
        batch.draw(shade, footprint.x + footprint.width, footprint.y, 24f, footprint.height);
    }

    // has to be drawn after the stuff inside it
    @Override
    public float getDepth() {
        return footprint.y - 1f;
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (alpha < 0.02f) return;
        super.draw(batch);
        if (!sign.isEmpty()) drawSign(batch);
        if (!note.isEmpty()) drawNote(batch);
        batch.setColor(Color.WHITE);
    }

    private void drawSign(SpriteBatch batch) {
        float width = sign.length() * SIGN_LETTER + 14f;
        float x = footprint.x + (footprint.width - width) / 2f;
        float y = footprint.y + SIGN_Y;
        batch.setColor(signColor.r, signColor.g, signColor.b, alpha);
        signBoard.draw(batch, x, y, width, SIGN_HEIGHT);
        font.getData().setScale(2f);
        font.setColor(0.95f, 0.91f, 0.8f, alpha);
        font.draw(batch, sign, x + 7f, y + SIGN_HEIGHT - 2f);
    }

    private void drawNote(SpriteBatch batch) {
        float width = note.length() * NOTE_LETTER + 10f;
        float x = noteX;
        float y = footprint.y + 12f;
        Color ink = new Color(0.2f, 0.16f, 0.14f, alpha);
        switch (noteStyle) {
            case "strip":
                x = footprint.x + (footprint.width - width) / 2f;
                y = footprint.y + SIGN_Y - NOTE_HEIGHT;
                break;
            case "hang":
                y = footprint.y + 16f;
                ink.set(0.95f, 0.88f, 0.7f, alpha);
                break;
            case "box":
                y = footprint.y + SIGN_Y + 2f;
                ink.set(1f, 1f, 1f, alpha);
                break;
            case "paint":
                ink.set(0.72f, 0.13f, 0.11f, alpha);
                y = footprint.y + SIGN_Y + 2f;
                break;
            default: break;
        }
        // keeps long notes on the wall
        x = Math.min(x, footprint.x + footprint.width - width - 4f);
        batch.setColor(1f, 1f, 1f, alpha);
        float height = noteStyle.equals("hang") ? NOTE_HEIGHT + 8f : NOTE_HEIGHT;
        if (noteBoard != null) noteBoard.draw(batch, x, y, width, height);
        tinyFont.getData().setScale(2f);
        tinyFont.setColor(ink);
        tinyFont.draw(batch, note, x + width / 2f + 1f, y + 15f, 0f, Align.center, false);
    }
}
