package com.GroupF.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import java.util.HashMap;
import java.util.Map;

public class AssetManager {
    private static AssetManager instance;
    private Map<String, TextureRegion> textureRegionMap;
    private Map<String, Animation<TextureRegion>> animationMap;
    private Map<String, Texture> textureMap;
    private Map<String, Sound> soundMap;
    private Map<String, Music> musicMap;

    private AssetManager() {
        textureRegionMap=new HashMap<>();
        animationMap=new HashMap<>();
        textureMap=new HashMap<>();
        soundMap=new HashMap<>();
        musicMap=new HashMap<>();
    }
    public static AssetManager getInstance() {
        if (instance == null) {
            instance = new AssetManager();
        }
        return instance;
    }

    public Texture loadTexture(String filename) {
        if (textureMap.containsKey(filename)){
            return textureMap.get(filename);
        }
        if(Gdx.files!=null && Gdx.files.internal(filename).exists()){
            Texture texture=new Texture(Gdx.files.internal(filename));
            textureMap.put(filename, texture);
            return texture;
        }
        else {
            return null;
        }
    }

    // Register a single region
    public void registerRegion(String key, TextureRegion region) {
        textureRegionMap.put(key, region);
    }

    // Extract a specific cell from the sprite sheet at [row][col]
    public void registerRegionFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int col) {
        Texture tex = loadTexture(filename);
        if (tex != null) {
            TextureRegion[][] grid = TextureRegion.split(tex, tileWidth, tileHeight);
            // TODO: Store the region grid[row][col] in textureRegionMap under this key
            textureRegionMap.put(key, grid[row][col]);
        }
    }

    // Convenience overload: register an animation starting at column 0 with PlayMode.LOOP
    public void registerAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int numFrames, float frameDuration) {
        registerAnimationFromSheet(key, filename, tileWidth, tileHeight, row, 0, numFrames, frameDuration, Animation.PlayMode.LOOP);
    }

    // Register a sequence of horizontal frames as an Animation object
    public void registerAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int startCol, int numFrames, float frameDuration, Animation.PlayMode playMode) {
        Texture tex = loadTexture(filename);
        if (tex != null) {
            TextureRegion[][] grid = TextureRegion.split(tex, tileWidth, tileHeight);
            TextureRegion[] frames=new TextureRegion[numFrames];
            for (int i = 0; i<numFrames; i++){
                frames[i]=grid[row][startCol+i];
            }
            Animation<TextureRegion> anim = new Animation<TextureRegion>(frameDuration, frames);
            anim.setPlayMode(playMode);
            animationMap.put(key,anim);
            textureRegionMap.put(key, frames[0]);
        }
    }
    public void registerFlippedAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int numFrames, float frameDuration, boolean flipX, boolean flipY) {
        registerFlippedAnimationFromSheet(key, filename, tileWidth, tileHeight, row, 0, numFrames, frameDuration, Animation.PlayMode.LOOP, flipX, flipY);
    }
    public void registerFlippedAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int startCol, int numFrames, float frameDuration, Animation.PlayMode playMode, boolean flipX, boolean flipY) {
        Texture tex = loadTexture(filename);
        if (tex != null) {
            TextureRegion[][] grid = TextureRegion.split(tex, tileWidth, tileHeight);
            TextureRegion[] frames=new TextureRegion[numFrames];
            for (int i = 0; i<numFrames; i++){
                TextureRegion frame=new TextureRegion(grid[row][startCol+i]);
                frame.flip(flipX, flipY);
                frames[i]=frame;
            }
            Animation<TextureRegion> anim = new Animation<>(frameDuration, frames);
            anim.setPlayMode(playMode);
            animationMap.put(key,anim);
            textureRegionMap.put(key, frames[0]);
        }
    }

    public TextureRegion getTextureRegion(String key) {
        return textureRegionMap.get(key);
    }

    public TextureRegion getRegion(String key) {
        return getTextureRegion(key);
    }

    public Animation<TextureRegion> getAnimation(String key) {
        return animationMap.get(key);
    }

    //fill this in later to assign sprite keys to things
    public void init() {

    }

    public void registerSoundFromAssets(String key, String filename){
        Sound sound=Gdx.audio.newSound(Gdx.files.internal(filename));
        soundMap.put(key, sound);
    }

    public void registerMusicFromAssets(String key, String filename){
        Music music=Gdx.audio.newMusic(Gdx.files.internal(filename));
        musicMap.put(key, music);
    }

    public void playSound(String key){
        Sound sound=soundMap.get(key);
        if (sound!=null){
            sound.play();
        }
    }

    public void playMusic(String key, boolean loops){
        Music music=musicMap.get(key);
        if (music!=null){
            music.setLooping(loops);
            music.play();
        }
    }
    public void dispose() {
        for(Texture texture:textureMap.values()){
            texture.dispose();
        }
        for(Sound sound:soundMap.values()){
            sound.dispose();
        }
        for(Music music:musicMap.values()){
            music.dispose();
        }
        textureRegionMap.clear();
        animationMap.clear();
        textureMap.clear();
        soundMap.clear();
        musicMap.clear();
    }
}
