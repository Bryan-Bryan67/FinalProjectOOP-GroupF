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
    private String currentMusicKey;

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
            if (row < 0 || row >= grid.length || col < 0 || col >= grid[row].length) {
                System.err.println("[AssetManager] Skipping '" + key + "': cell [" + row + "][" + col + "] out of bounds for " + filename + " (" + grid.length + " rows)");
                return;
            }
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
            if (row < 0 || row >= grid.length || startCol < 0 || startCol + numFrames > grid[row].length) {
                System.err.println("[AssetManager] Skipping animation '" + key + "': row " + row + " cols " + startCol + ".." + (startCol + numFrames - 1) + " out of bounds for " + filename);
                return;
            }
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
            if (row < 0 || row >= grid.length || startCol < 0 || startCol + numFrames > grid[row].length) {
                System.err.println("[AssetManager] Skipping flipped animation '" + key + "': row " + row + " cols " + startCol + ".." + (startCol + numFrames - 1) + " out of bounds for " + filename);
                return;
            }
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

    public void init() {
        //Player unarmed
        //NOTE:F means FRONT, R means RIGHT, B means Back, L means LEFT
        registerRegionFromSheet("PlayerUnarmedF","PlayerWeapons1.png", 16,16, 0, 4);
        registerRegionFromSheet("PlayerUnarmedR","PlayerWeapons1.png", 16,16, 0, 5);
        registerRegionFromSheet("PlayerUnarmedB","PlayerWeapons1.png", 16,16, 0, 6);
        registerRegionFromSheet("PlayerUnarmedL","PlayerWeapons1.png", 16,16, 0, 7);

        //Player knife
        //NOTE:F means FRONT, R means RIGHT, B means Back, L means LEFT
        registerRegionFromSheet("PlayerKnifeF","PlayerWeapons1.png", 16,16, 2, 4);
        registerRegionFromSheet("PlayerKnifeR","PlayerWeapons1.png", 16,16, 2, 5);
        registerRegionFromSheet("PlayerKnifeB","PlayerWeapons1.png", 16,16, 2, 6);
        registerRegionFromSheet("PlayerKnifeL","PlayerWeapons1.png", 16,16, 2, 7);

        //Player Bat
        //NOTE:F means FRONT, R means RIGHT, B means Back, L means LEFT
        registerRegionFromSheet("PlayerBatF","PlayerWeapons1.png", 16,16, 3, 4);
        registerRegionFromSheet("PlayerBatR","PlayerWeapons1.png", 16,16, 3, 5);
        registerRegionFromSheet("PlayerBatB","PlayerWeapons1.png", 16,16, 3, 6);
        registerRegionFromSheet("PlayerBatL","PlayerWeapons1.png", 16,16, 3, 7);

        //Player Katana
        //NOTE:F means FRONT, R means RIGHT, B means Back, L means LEFT
        registerRegionFromSheet("PlayerKatanaF","PlayerWeapons1.png", 16,16, 4, 4);
        registerRegionFromSheet("PlayerKatanaR","PlayerWeapons1.png", 16,16, 4, 5);
        registerRegionFromSheet("PlayerKatanaB","PlayerWeapons1.png", 16,16, 4, 6);
        registerRegionFromSheet("PlayerKatanaL","PlayerWeapons1.png", 16,16, 4, 7);

        //Player pistol
        //NOTE:F means FRONT, R means RIGHT, B means Back, L means LEFT
        registerRegionFromSheet("PlayerPistolF","PlayerWeapons1.png", 16,16, 0, 0);
        registerRegionFromSheet("PlayerPistolR","PlayerWeapons1.png", 16,16, 0, 1);
        registerRegionFromSheet("PlayerPistolB","PlayerWeapons1.png", 16,16, 0, 2);
        registerRegionFromSheet("PlayerPistolL","PlayerWeapons1.png", 16,16, 0, 3);
        registerRegionFromSheet("PlayerPistolShotF","PlayerWeapons1.png", 16,16, 1, 0);
        registerRegionFromSheet("PlayerPistolShotR","PlayerWeapons1.png", 16,16, 1, 1);
        registerRegionFromSheet("PlayerPistolShotB","PlayerWeapons1.png", 16,16, 1, 2);
        registerRegionFromSheet("PlayerPistolShotL","PlayerWeapons1.png", 16,16, 1, 3);

        //Player AK47
        //NOTE:F means FRONT, R means RIGHT, B means Back, L means LEFT
        registerRegionFromSheet("PlayerAK47F","PlayerWeapons1.png", 16,16, 2, 0);
        registerRegionFromSheet("PlayerAK47R","PlayerWeapons1.png", 16,16, 2, 1);
        registerRegionFromSheet("PlayerAK47B","PlayerWeapons1.png", 16,16, 2, 2);
        registerRegionFromSheet("PlayerAK47L","PlayerWeapons1.png", 16,16, 2, 3);
        registerRegionFromSheet("PlayerAK47ShotF","PlayerWeapons1.png", 16,16, 3, 0);
        registerRegionFromSheet("PlayerAK47ShotR","PlayerWeapons1.png", 16,16, 3, 1);
        registerRegionFromSheet("PlayerAK47ShotB","PlayerWeapons1.png", 16,16, 3, 2);
        registerRegionFromSheet("PlayerAK47ShotL","PlayerWeapons1.png", 16,16, 3, 3);

        //Player Shotgun
        //NOTE:F means FRONT, R means RIGHT, B means Back, L means LEFT
        registerRegionFromSheet("PlayerShotgunF","PlayerWeapons1.png", 16,16, 4, 0);
        registerRegionFromSheet("PlayerShotgunR","PlayerWeapons1.png", 16,16, 4, 1);
        registerRegionFromSheet("PlayerShotgunB","PlayerWeapons1.png", 16,16, 4, 2);
        registerRegionFromSheet("PlayerShotgunL","PlayerWeapons1.png", 16,16, 4, 3);
        registerRegionFromSheet("PlayerShotgunShotF","PlayerWeapons1.png", 16,16, 5, 0);
        registerRegionFromSheet("PlayerShotgunShotR","PlayerWeapons1.png", 16,16, 5, 1);
        registerRegionFromSheet("PlayerShotgunShotB","PlayerWeapons1.png", 16,16, 5, 2);
        registerRegionFromSheet("PlayerShotgunShotL","PlayerWeapons1.png", 16,16, 5, 3);

        //Player sniper
        //NOTE:F means FRONT, R means RIGHT, B means Back, L means LEFT
        registerRegionFromSheet("PlayerSniperF","PlayerWeapons1.png", 16,16, 6, 0);
        registerRegionFromSheet("PlayerSniperR","PlayerWeapons1.png", 16,16, 6, 1);
        registerRegionFromSheet("PlayerSniperB","PlayerWeapons1.png", 16,16, 6, 2);
        registerRegionFromSheet("PlayerSniperL","PlayerWeapons1.png", 16,16, 6, 3);
        registerRegionFromSheet("PlayerSniperShotF","PlayerWeapons1.png", 16,16, 7, 0);
        registerRegionFromSheet("PlayerSniperShotR","PlayerWeapons1.png", 16,16, 7, 1);
        registerRegionFromSheet("PlayerSniperShotB","PlayerWeapons1.png", 16,16, 7, 2);
        registerRegionFromSheet("PlayerSniperShotL","PlayerWeapons1.png", 16,16, 7, 3);

        //items and icons
        registerRegionFromSheet("Medkit","itemsAndIcons.png", 16,16, 0, 0);
        registerRegionFromSheet("BodyArmor","itemsAndIcons.png", 16,16, 0, 1);
        registerRegionFromSheet("Grenade","itemsAndIcons.png", 16,16, 0, 2);
        registerRegionFromSheet("HP icon","itemsAndIcons.png", 16,16, 0, 4);
        registerRegionFromSheet("Armor icon","itemsAndIcons.png", 16,16, 0, 5);

        //Slashers
        //NOTE:F means FRONT, R means RIGHT, B means Back, L means LEFT
        registerRegionFromSheet("SlasherF","enemies.png", 16,16, 0, 0);
        registerRegionFromSheet("SlasherR","enemies.png", 16,16, 0, 1);
        registerRegionFromSheet("SlasherB","enemies.png", 16,16, 0, 2);
        registerRegionFromSheet("SlasherL","enemies.png", 16,16, 0, 3);
        registerRegionFromSheet("SlasherHitF","enemies.png", 16,16, 1, 0);
        registerRegionFromSheet("SlasherHitR","enemies.png", 16,16, 1, 1);
        registerRegionFromSheet("SlasherHitB","enemies.png", 16,16, 1, 2);
        registerRegionFromSheet("SlasherHitL","enemies.png", 16,16, 1, 3);

        //Mutated
        //NOTE:F means FRONT, R means RIGHT, B means Back, L means LEFT
        registerRegionFromSheet("MutatedF","enemies.png", 16,16, 0, 4);
        registerRegionFromSheet("MutatedR","enemies.png", 16,16, 0, 5);
        registerRegionFromSheet("MutatedB","enemies.png", 16,16, 0, 6);
        registerRegionFromSheet("MutatedL","enemies.png", 16,16, 0, 7);
        registerRegionFromSheet("MutatedHitF","enemies.png", 16,16, 1, 4);
        registerRegionFromSheet("MutatedHitR","enemies.png", 16,16, 1, 5);
        registerRegionFromSheet("MutatedHitB","enemies.png", 16,16, 1, 6);
        registerRegionFromSheet("MutatedHitL","enemies.png", 16,16, 1, 7);

        //Bastion
        //NOTE:F means FRONT, R means RIGHT, B means Back, L means LEFT
        registerRegionFromSheet("BastionF","enemies.png", 16,16, 3, 0);
        registerRegionFromSheet("BastionR","enemies.png", 16,16, 3, 1);
        registerRegionFromSheet("BastionB","enemies.png", 16,16, 3, 2);
        registerRegionFromSheet("BastionL","enemies.png", 16,16, 3, 3);
        registerRegionFromSheet("BastionHitF","enemies.png", 16,16, 4, 0);
        registerRegionFromSheet("BastionHitR","enemies.png", 16,16, 4, 1);
        registerRegionFromSheet("BastionHitB","enemies.png", 16,16, 4, 2);
        registerRegionFromSheet("BastionHitL","enemies.png", 16,16, 4, 3);

        //Guards
        //NOTE:F means FRONT, R means RIGHT, B means Back, L means LEFT
        registerRegionFromSheet("GuardsF","BossAndMiniBoss.png", 16,16, 2, 0);
        registerRegionFromSheet("GuardsR","BossAndMiniBoss.png", 16,16, 2, 1);
        registerRegionFromSheet("GuardsB","BossAndMiniBoss.png", 16,16, 2, 2);
        registerRegionFromSheet("GuardsL","BossAndMiniBoss.png", 16,16, 2, 3);
        registerRegionFromSheet("GuardsHitF","BossAndMiniBoss.png", 16,16, 3, 0);
        registerRegionFromSheet("GuardsHitR","BossAndMiniBoss.png", 16,16, 3, 1);
        registerRegionFromSheet("GuardsHitB","BossAndMiniBoss.png", 16,16, 3, 2);
        registerRegionFromSheet("GuardsHitL","BossAndMiniBoss.png", 16,16, 3, 3);
        registerRegionFromSheet("GuardsSummonF","BossAndMiniBoss.png", 16,16, 2, 4);
        registerRegionFromSheet("GuardsSummonR","BossAndMiniBoss.png", 16,16, 2, 5);
        registerRegionFromSheet("GuardsSummonB","BossAndMiniBoss.png", 16,16, 2, 6);
        registerRegionFromSheet("GuardsSummonL","BossAndMiniBoss.png", 16,16, 2, 7);
        registerRegionFromSheet("GuardsHitSummonF","BossAndMiniBoss.png", 16,16, 3, 4);
        registerRegionFromSheet("GuardsHitSummonR","BossAndMiniBoss.png", 16,16, 3, 5);
        registerRegionFromSheet("GuardsHitSummonB","BossAndMiniBoss.png", 16,16, 3, 6);
        registerRegionFromSheet("GuardsHitSummonL","BossAndMiniBoss.png", 16,16, 3, 7);

        //Guards
        //NOTE:F means FRONT, R means RIGHT, B means Back, L means LEFT
        registerRegionFromSheet("KingF","BossAndMiniBoss.png", 16,16, 0, 0);
        registerRegionFromSheet("KingR","BossAndMiniBoss.png", 16,16, 0, 1);
        registerRegionFromSheet("KingB","BossAndMiniBoss.png", 16,16, 0, 2);
        registerRegionFromSheet("KingL","BossAndMiniBoss.png", 16,16, 0, 3);
        registerRegionFromSheet("KingHitF","BossAndMiniBoss.png", 16,16, 1, 0);
        registerRegionFromSheet("KingHitR","BossAndMiniBoss.png", 16,16, 1, 1);
        registerRegionFromSheet("KingHitB","BossAndMiniBoss.png", 16,16, 1, 2);
        registerRegionFromSheet("KingHitL","BossAndMiniBoss.png", 16,16, 1, 3);
        registerRegionFromSheet("KingSummonF","BossAndMiniBoss.png", 16,16, 0, 4);
        registerRegionFromSheet("KingSummonR","BossAndMiniBoss.png", 16,16, 0, 5);
        registerRegionFromSheet("KingSummonB","BossAndMiniBoss.png", 16,16, 0, 6);
        registerRegionFromSheet("KingSummonL","BossAndMiniBoss.png", 16,16, 0, 7);
        registerRegionFromSheet("KingHitSummonF","BossAndMiniBoss.png", 16,16, 1, 4);
        registerRegionFromSheet("KingHitSummonR","BossAndMiniBoss.png", 16,16, 1, 5);
        registerRegionFromSheet("KingHitSummonB","BossAndMiniBoss.png", 16,16, 1, 6);
        registerRegionFromSheet("KingHitSummonL","BossAndMiniBoss.png", 16,16, 1, 7);

        //projectiles
        registerRegionFromSheet("PlayerBullet","projectiles.png", 16,8, 0, 0);
        registerRegionFromSheet("EnemyBullet","projectiles.png", 16,8, 0, 1);

        //Weapons
        //i think this for inventory/crafting menu would do too
        registerRegionFromSheet("Pistol","WeaponsDropped.png", 16,16, 0, 0);
        registerRegionFromSheet("AK47","WeaponsDropped.png", 16,16, 0, 1);
        registerRegionFromSheet("Shotgun","WeaponsDropped.png", 16,16, 0, 2);
        registerRegionFromSheet("Sniper","WeaponsDropped.png", 16,16, 0, 3);
        registerRegionFromSheet("Knife","WeaponsDropped.png", 16,16, 0, 4);
        registerRegionFromSheet("Bat","WeaponsDropped.png", 16,16, 0, 5);
        registerRegionFromSheet("Katana","WeaponsDropped.png", 16,16, 0, 6);

        //Materials
        registerRegionFromSheet("Cloth","materials.png", 16,16, 0, 0);
        registerRegionFromSheet("Wood","materials.png", 16,16, 0, 1);
        registerRegionFromSheet("Gunpowder","materials.png", 16,16, 0, 2);
        registerRegionFromSheet("Metal","materials.png", 16,16, 0, 3);

        //explosion (sprite by Tokka on itch.io)
        registerAnimationFromSheet("Explosion", "bk_explo_one.png", 64, 51, 0, 0,32, 0.04f, Animation.PlayMode.NORMAL);

        // Sound effects
        registerSoundFromAssets("ak_fire", "Audio FIles/ak_fire.wav");
        registerSoundFromAssets("armor_recharge", "Audio FIles/ArmorRecharge.wav");
        registerSoundFromAssets("bat_swing", "Audio FIles/Baseballbat_swing.wav");
        registerSoundFromAssets("bastion_attack", "Audio FIles/Bastion_attack.wav");
        registerSoundFromAssets("bastion_death", "Audio FIles/Bastion_death.wav");
        registerSoundFromAssets("bomb_sfx", "Audio FIles/Bomb_Sfx.wav");
        registerSoundFromAssets("guard_attack", "Audio FIles/Guard_attacks.wav");
        registerSoundFromAssets("guard_death", "Audio FIles/Guard_death.wav");
        registerSoundFromAssets("katana_swing", "Audio FIles/katana_swing.wav");
        registerSoundFromAssets("king_attack", "Audio FIles/King_attack.wav");
        registerSoundFromAssets("king_death", "Audio FIles/King_death.wav");
        registerSoundFromAssets("knife_swing", "Audio FIles/knife_swing.wav");
        registerSoundFromAssets("medkit_use", "Audio FIles/medkit_use.wav");
        registerSoundFromAssets("menu_click", "Audio FIles/MenuButton_Click.wav");
        registerSoundFromAssets("mutated_spit", "Audio FIles/Muatated_spit.wav");
        registerSoundFromAssets("pistol_fire", "Audio FIles/pistol_fire.wav");
        registerSoundFromAssets("player_death", "Audio FIles/Player_death.wav");
        registerSoundFromAssets("player_walk_1", "Audio FIles/Player_walk (1).wav");
        registerSoundFromAssets("player_walk_2", "Audio FIles/Player_walk (2).wav");
        registerSoundFromAssets("shotgun_fire", "Audio FIles/shotgun_fire.wav");
        registerSoundFromAssets("slasher_mutated_death", "Audio FIles/SlashernMutatedDeath.wav");
        registerSoundFromAssets("slasher_hit", "Audio FIles/Slasher_hit.wav");
        registerSoundFromAssets("sniper_fire", "Audio FIles/Sniper_fire.wav");
        registerSoundFromAssets("wave_countdown", "Audio FIles/Wave_countdown.wav");

        // Music tracks
        registerMusicFromAssets("menu_music", "Audio FIles/Menu_music.mp3");
        registerMusicFromAssets("early_music", "Audio FIles/Earlygame_music.mp3");
        registerMusicFromAssets("mid_late_music", "Audio FIles/MidTolatewave_music.mp3");
        registerMusicFromAssets("final_wave_music", "Audio FIles/FinalWave_music.mp3");
    }

    public void registerSoundFromAssets(String key, String filename){
        if (Gdx.audio == null || Gdx.files == null || !Gdx.files.internal(filename).exists()) return;
        try {
            Sound sound=Gdx.audio.newSound(Gdx.files.internal(filename));
            soundMap.put(key, sound);
        } catch (Exception e) {
            System.err.println("[AssetManager] Skipping sound '" + key + "' (" + filename + "): " + e.getMessage());
        }
    }

    public void registerMusicFromAssets(String key, String filename){
        if (Gdx.audio == null || Gdx.files == null || !Gdx.files.internal(filename).exists()) return;
        try {
            Music music=Gdx.audio.newMusic(Gdx.files.internal(filename));
            musicMap.put(key, music);
        } catch (Exception e) {
            System.err.println("[AssetManager] Skipping music '" + key + "' (" + filename + "): " + e.getMessage());
        }
    }

    public void playSound(String key){
        Sound sound=soundMap.get(key);
        if (sound!=null){
            sound.play();
        }
    }

    public void playMusic(String key, boolean loops){
        Music music=musicMap.get(key);
        if (music == null) return;
        if (key.equals(currentMusicKey) && music.isPlaying()) return;
        stopMusic();
        currentMusicKey = key;
        music.setLooping(loops);
        music.play();
    }

    public void stopMusic(){
        if (currentMusicKey != null) {
            Music prev = musicMap.get(currentMusicKey);
            if (prev != null) prev.stop();
            currentMusicKey = null;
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
        currentMusicKey = null;
    }
}
