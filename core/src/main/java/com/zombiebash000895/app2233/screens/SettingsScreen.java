package com.zombiebash000895.app2233.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.zombiebash000895.app2233.Constants;
import com.zombiebash000895.app2233.MainGame;
import com.zombiebash000895.app2233.UiFactory;

public class SettingsScreen implements Screen {

    private static final String BG = "ui/settings.png";

    private final MainGame game;
    private final Preferences prefs;
    private Stage stage;
    private StretchViewport viewport;

    // Toggle state
    private boolean musicOn;
    private boolean sfxOn;
    private boolean vibrationOn;

    // Toggle buttons (kept as fields so we can update their colors)
    private TextButton musicToggle;
    private TextButton sfxToggle;
    private TextButton vibrationToggle;

    public SettingsScreen(MainGame game) {
        this.game = game;
        prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);

        // Load saved state
        musicOn     = prefs.getBoolean(Constants.PREF_MUSIC,     true);
        sfxOn       = prefs.getBoolean(Constants.PREF_SFX,       true);
        vibrationOn = prefs.getBoolean(Constants.PREF_VIBRATION, true);

        game.musicEnabled     = musicOn;
        game.sfxEnabled       = sfxOn;
        game.vibrationEnabled = vibrationOn;

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage = new Stage(viewport, game.batch);

        buildUI();
        registerInput();

        game.playMusic("sounds/music/music_menu.ogg");
    }

    private void buildUI() {
        TextButton.TextButtonStyle rectStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle roundStyle = UiFactory.makeRoundStyle(game.manager, game.fontBody);

        // SETTINGS title — libgdxY = 854 - 55 - 60 = 739
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, Color.valueOf(Constants.COLOR_PRIMARY));
        Label titleLbl = new Label("SETTINGS", titleStyle);
        titleLbl.setSize(320f, 60f);
        titleLbl.setPosition((Constants.WORLD_WIDTH - 320f) / 2f, 739f);
        titleLbl.setAlignment(Align.center);
        stage.addActor(titleLbl);

        // ── MUSIC row — libgdxY = 854 - 148 - 100 = 606 ──────────────────────────
        // Row label
        Label.LabelStyle rowStyle = new Label.LabelStyle(game.fontBody, Color.valueOf(Constants.COLOR_ACCENT));
        Label musicLbl = new Label("MUSIC", rowStyle);
        musicLbl.setPosition(50f, 656f);   // center of row at 606 + 50 = 656
        stage.addActor(musicLbl);

        // Toggle button (ON/OFF)
        musicToggle = UiFactory.makeButton(musicOn ? "ON" : "OFF", rectStyle, 120f, 44f);
        musicToggle.setPosition(Constants.WORLD_WIDTH - 50f - 120f, 634f);
        applyToggleColor(musicToggle, musicOn);
        musicToggle.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                musicOn = !musicOn;
                game.musicEnabled = musicOn;
                prefs.putBoolean(Constants.PREF_MUSIC, musicOn);
                prefs.flush();
                musicToggle.setText(musicOn ? "ON" : "OFF");
                applyToggleColor(musicToggle, musicOn);
                if (game.currentMusic != null) {
                    if (musicOn) game.currentMusic.play();
                    else game.currentMusic.pause();
                }
                playToggle();
            }
        });
        stage.addActor(musicToggle);

        // ── SFX row — libgdxY = 854 - 270 - 100 = 484 ────────────────────────────
        Label sfxLbl = new Label("SFX", rowStyle);
        sfxLbl.setPosition(50f, 534f);
        stage.addActor(sfxLbl);

        sfxToggle = UiFactory.makeButton(sfxOn ? "ON" : "OFF", rectStyle, 120f, 44f);
        sfxToggle.setPosition(Constants.WORLD_WIDTH - 50f - 120f, 512f);
        applyToggleColor(sfxToggle, sfxOn);
        sfxToggle.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                sfxOn = !sfxOn;
                game.sfxEnabled = sfxOn;
                prefs.putBoolean(Constants.PREF_SFX, sfxOn);
                prefs.flush();
                sfxToggle.setText(sfxOn ? "ON" : "OFF");
                applyToggleColor(sfxToggle, sfxOn);
                playToggle();
            }
        });
        stage.addActor(sfxToggle);

        // ── VIBRATION row — libgdxY = 854 - 392 - 100 = 362 ─────────────────────
        Label vibLbl = new Label("VIBRATION", rowStyle);
        vibLbl.setPosition(50f, 412f);
        stage.addActor(vibLbl);

        vibrationToggle = UiFactory.makeButton(vibrationOn ? "ON" : "OFF", rectStyle, 120f, 44f);
        vibrationToggle.setPosition(Constants.WORLD_WIDTH - 50f - 120f, 390f);
        applyToggleColor(vibrationToggle, vibrationOn);
        vibrationToggle.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                vibrationOn = !vibrationOn;
                game.vibrationEnabled = vibrationOn;
                prefs.putBoolean(Constants.PREF_VIBRATION, vibrationOn);
                prefs.flush();
                vibrationToggle.setText(vibrationOn ? "ON" : "OFF");
                applyToggleColor(vibrationToggle, vibrationOn);
                playToggle();
            }
        });
        stage.addActor(vibrationToggle);

        // BACK button — libgdxY = 854 - 20 - 44 = 790
        TextButton backBtn = UiFactory.makeButton("BACK", roundStyle,
                Constants.BTN_W_SMALL, Constants.BTN_H_SMALL);
        backBtn.setPosition(20f, 790f);
        backBtn.setColor(Color.valueOf(Constants.COLOR_ACCENT));
        backBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                playBack();
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(backBtn);
    }

    private void applyToggleColor(TextButton btn, boolean on) {
        Color toggleOn  = Color.valueOf(Constants.COLOR_PRIMARY);
        Color toggleOff = new Color(0.35f, 0.35f, 0.35f, 1f);
        btn.setColor(on ? toggleOn : toggleOff);
        btn.getLabel().setColor(on ? Color.valueOf(Constants.COLOR_BG) : Color.WHITE);
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(new com.badlogic.gdx.InputMultiplexer(
            stage,
            new com.badlogic.gdx.InputAdapter() {
                @Override public boolean keyDown(int keycode) {
                    if (keycode == Input.Keys.BACK) {
                        playBack();
                        game.setScreen(new MainMenuScreen(game));
                        return true;
                    }
                    return false;
                }
            }
        ));
    }

    private void playToggle() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_toggle.ogg", Sound.class).play(0.5f);
    }

    private void playBack() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_button_back.ogg", Sound.class).play(1.0f);
    }

    @Override
    public void show() {
        registerInput();
        game.playMusic("sounds/music/music_menu.ogg");
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.setColor(Color.WHITE);
        game.batch.begin();
        game.batch.draw(game.manager.get(BG, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) { viewport.update(width, height, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        stage.dispose();
    }
}
