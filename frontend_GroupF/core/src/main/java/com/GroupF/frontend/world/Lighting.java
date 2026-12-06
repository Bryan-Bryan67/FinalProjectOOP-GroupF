package com.GroupF.frontend.world;

import com.GroupF.frontend.Assets;
import com.GroupF.frontend.map.Light;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;
import java.util.List;

// draws lights on a small texture then multiplies it over the world
public class Lighting implements Disposable {
    private static final Color LAMP = new Color(1f, 0.78f, 0.46f, 0.75f);
    private static final Color TORCH = new Color(1f, 0.95f, 0.82f, 0.8f);
    private static final Color AROUND_PLAYER = new Color(0.8f, 0.82f, 0.9f, 0.5f);
    private static final Color EXIT = new Color(0.3f, 1f, 0.45f, 0.9f);
    private static final float INDOOR_LIGHT = 0.72f;

    private final Assets assets;
    private FrameBuffer buffer;
    private final Color ambient = new Color();
    private final List<float[]> glows = new ArrayList<>();
    private float time;
    private float indoor;
    private float darkness;

    public Lighting(Assets assets) {
        this.assets = assets;
    }

    public void resize(float width, float height) {
        dispose();
        // low = quarter size light texture, high = half size, softer and less blocky
        float quality = assets.graphics.isHighLights() ? 0.5f : 0.25f;
        buffer = new FrameBuffer(Pixmap.Format.RGB888, Math.max(1, (int) (width * quality)),
            Math.max(1, (int) (height * quality)), false);
        buffer.getColorBufferTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    }

    public void update(float delta, GameClock clock, boolean indoors) {
        time += delta;
        indoor = MathUtils.lerp(indoor, indoors ? 1f : 0f, Math.min(1f, delta * 5f));
        clock.getLight(ambient);
        darkness = clock.getDarkness(ambient);
        ambient.mul(MathUtils.lerp(1f, INDOOR_LIGHT, indoor) * assets.graphics.getBrightness() / 100f);
        ambient.a = 1f;
    }

    // extra light just for this frame, like the bus headlights
    public void addGlow(float x, float y, float radius, Color color) {
        glows.add(new float[]{x, y, radius, color.r, color.g, color.b, color.a});
    }

    public float getTime() {
        return time;
    }

    // exit is null till extraction opens
    public void drawLights(OrthographicCamera camera, List<Light> lights, Vector2 player, Vector2 aim, Rectangle exit) {
        buffer.begin();
        ScreenUtils.clear(ambient);
        assets.batch.setProjectionMatrix(camera.combined);
        assets.batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        assets.batch.begin();
        for (int i = 0; i < lights.size(); i++) {
            Light light = lights.get(i);
            // every 5th lamp is broken so it flickers
            float power = i % 5 == 3 && MathUtils.sin(time * 9f + i) + MathUtils.sin(time * 23f) > 0.6f ? 0.3f : 1f;
            glow(light.x, light.y, light.radius, LAMP, power * darkness * light.getVisibility());
        }
        glow(player.x, player.y, 150f, AROUND_PLAYER, darkness);
        assets.batch.setColor(TORCH.r, TORCH.g, TORCH.b, TORCH.a * darkness);
        float angle = MathUtils.atan2(aim.y - player.y, aim.x - player.x) * MathUtils.radiansToDegrees;
        assets.batch.draw(assets.cone, player.x, player.y - 180f, 0f, 180f, 360f, 360f, 1f, 1f, angle,
            0, 0, assets.cone.getWidth(), assets.cone.getHeight(), false, false);
        for (float[] g : glows) {
            assets.batch.setColor(g[3], g[4], g[5], g[6]);
            assets.batch.draw(assets.light, g[0] - g[2], g[1] - g[2], g[2] * 2f, g[2] * 2f);
        }
        glows.clear();
        if (exit != null) {
            glow(exit.x + exit.width / 2f, exit.y + exit.height / 2f, 120f, EXIT, 0.75f + 0.25f * MathUtils.sin(time * 4f));
        }
        assets.batch.end();
        assets.batch.setColor(Color.WHITE);
        assets.batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        buffer.end();
    }

    private void glow(float x, float y, float radius, Color color, float power) {
        assets.batch.setColor(color.r, color.g, color.b, color.a * power);
        assets.batch.draw(assets.light, x - radius, y - radius, radius * 2f, radius * 2f);
    }

    public void apply(OrthographicCamera camera) {
        Texture texture = buffer.getColorBufferTexture();
        assets.batch.setProjectionMatrix(camera.combined);
        assets.batch.setBlendFunction(GL20.GL_DST_COLOR, GL20.GL_ZERO);
        assets.batch.begin();
        // flipped bc frame buffers are upside down
        assets.batch.draw(texture, camera.position.x - camera.viewportWidth / 2f,
            camera.position.y - camera.viewportHeight / 2f, camera.viewportWidth, camera.viewportHeight,
            0, 0, texture.getWidth(), texture.getHeight(), false, true);
        assets.batch.end();
        assets.batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }

    @Override
    public void dispose() {
        if (buffer != null) buffer.dispose();
        buffer = null;
    }
}
