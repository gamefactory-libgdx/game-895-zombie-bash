package com.zombiebash000895.app2233;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.zombiebash000895.app2233.screens.MainMenuScreen;

public class MainGame extends Game {

    // ── Shared rendering ──────────────────────────────────────────────────────
    public SpriteBatch  batch;
    public AssetManager manager;

    // ── Fonts (generated at startup, shared across all screens) ──────────────
    public BitmapFont fontTitle;   // Skeleboom — titles, section headers
    public BitmapFont fontScore;   // Skeleboom — large score / HUD numbers
    public BitmapFont fontBody;    // Iomanoid  — buttons, labels
    public BitmapFont fontSmall;   // Iomanoid  — small UI text, descriptions
    public BitmapFont fontHud;     // Iomanoid  — in-game HUD

    // ── Audio state ───────────────────────────────────────────────────────────
    public boolean musicEnabled    = true;
    public boolean sfxEnabled      = true;
    public boolean vibrationEnabled = true;
    public Music   currentMusic    = null;

    // ── Gameplay state (passed between screens) ───────────────────────────────
    public int selectedLevel = Constants.LEVEL_VILLAGE;

    @Override
    public void create() {
        batch   = new SpriteBatch();
        manager = new AssetManager();

        generateFonts();
        loadCoreAssets();

        setScreen(new MainMenuScreen(this));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Font generation
    // ─────────────────────────────────────────────────────────────────────────

    private void generateFonts() {
        FreeTypeFontGenerator titleGen = new FreeTypeFontGenerator(
                Gdx.files.internal(Constants.FONT_TITLE));
        FreeTypeFontGenerator bodyGen  = new FreeTypeFontGenerator(
                Gdx.files.internal(Constants.FONT_BODY));

        FreeTypeFontParameter p = new FreeTypeFontParameter();
        Color outlineColor = new Color(0f, 0f, 0f, 0.85f);

        // Title font — large
        p.size        = Constants.FONT_SIZE_TITLE;
        p.borderWidth = 3;
        p.borderColor = outlineColor;
        fontTitle = titleGen.generateFont(p);

        // Score font — medium-large
        p.size        = Constants.FONT_SIZE_SCORE;
        p.borderWidth = 3;
        p.borderColor = outlineColor;
        fontScore = titleGen.generateFont(p);

        // Body font — standard
        p.size        = Constants.FONT_SIZE_BODY;
        p.borderWidth = 2;
        p.borderColor = outlineColor;
        fontBody = bodyGen.generateFont(p);

        // Small font
        p.size        = Constants.FONT_SIZE_SMALL;
        p.borderWidth = 1;
        p.borderColor = outlineColor;
        fontSmall = bodyGen.generateFont(p);

        // HUD font
        p.size        = Constants.FONT_SIZE_HUD;
        p.borderWidth = 2;
        p.borderColor = outlineColor;
        fontHud = bodyGen.generateFont(p);

        titleGen.dispose();
        bodyGen.dispose();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Core asset loading (music, SFX, shared textures)
    // ─────────────────────────────────────────────────────────────────────────

    private void loadCoreAssets() {
        // Music tracks
        manager.load("sounds/music/music_menu.ogg",      Music.class);
        manager.load("sounds/music/music_gameplay.ogg",  Music.class);
        manager.load("sounds/music/music_game_over.ogg", Music.class);

        // SFX
        manager.load("sounds/sfx/sfx_button_click.ogg",   Sound.class);
        manager.load("sounds/sfx/sfx_button_back.ogg",    Sound.class);
        manager.load("sounds/sfx/sfx_toggle.ogg",         Sound.class);
        manager.load("sounds/sfx/sfx_hit.ogg",            Sound.class);
        manager.load("sounds/sfx/sfx_game_over.ogg",      Sound.class);
        manager.load("sounds/sfx/sfx_level_complete.ogg", Sound.class);
        manager.load("sounds/sfx/sfx_power_up.ogg",       Sound.class);

        // Shared UI textures
        manager.load("ui/buttons/button_rectangle_depth_gradient.png", Texture.class);
        manager.load("ui/buttons/button_rectangle_depth_flat.png",     Texture.class);
        manager.load("ui/buttons/button_round_depth_gradient.png",     Texture.class);
        manager.load("ui/buttons/button_round_depth_flat.png",         Texture.class);
        manager.load("ui/buttons/star.png",                            Texture.class);
        manager.load("ui/buttons/star_outline.png",                    Texture.class);

        manager.finishLoading();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Music helpers
    // ─────────────────────────────────────────────────────────────────────────

    /** Play a looping track; no-op if the same track is already playing. */
    public void playMusic(String path) {
        Music requested = manager.get(path, Music.class);
        if (requested == currentMusic && currentMusic.isPlaying()) return;
        if (currentMusic != null) currentMusic.stop();
        currentMusic = requested;
        currentMusic.setLooping(true);
        currentMusic.setVolume(0.7f);
        if (musicEnabled) currentMusic.play();
    }

    /** Play a one-shot track (game over jingle — never loops). */
    public void playMusicOnce(String path) {
        if (currentMusic != null) currentMusic.stop();
        currentMusic = manager.get(path, Music.class);
        currentMusic.setLooping(false);
        currentMusic.setVolume(0.7f);
        if (musicEnabled) currentMusic.play();
    }

    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public void dispose() {
        batch.dispose();
        manager.dispose();
        fontTitle.dispose();
        fontScore.dispose();
        fontBody.dispose();
        fontSmall.dispose();
        fontHud.dispose();
    }
}
