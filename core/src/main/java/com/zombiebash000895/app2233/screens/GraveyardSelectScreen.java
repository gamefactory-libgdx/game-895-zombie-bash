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

public class GraveyardSelectScreen implements Screen {

    private static final String BG = "ui/graveyard_select.png";

    private final MainGame game;
    private Stage stage;
    private StretchViewport viewport;

    public GraveyardSelectScreen(MainGame game) {
        this.game = game;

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

        Color gold = Color.valueOf(Constants.COLOR_PRIMARY);
        Color dark = Color.valueOf(Constants.COLOR_BG);
        Color accent = Color.valueOf(Constants.COLOR_ACCENT);
        Color locked = new Color(0.4f, 0.4f, 0.4f, 1f);

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int highScore = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);
        boolean mansionUnlocked = highScore >= Constants.UNLOCK_MANSION_SCORE;
        boolean cryptUnlocked   = highScore >= Constants.UNLOCK_CRYPT_SCORE;

        // Title label — libgdxY = 854 - 80 - 60 = 714
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, gold);
        Label titleLbl = new Label("SELECT GRAVEYARD", titleStyle);
        titleLbl.setSize(360f, 60f);
        titleLbl.setPosition((Constants.WORLD_WIDTH - 360f) / 2f, 714f);
        titleLbl.setAlignment(Align.center);
        stage.addActor(titleLbl);

        // Three level cards side by side
        // Card size: 130 x 200, positions: x={20, 175, 330}, y=374
        // libgdxY = 854 - 290 - 190 = 374 (using height 190 for cards)
        float cardW = 130f, cardH = 190f;
        float cardY = 374f;
        float[] cardX = {20f, 175f, 330f};

        // VILLAGE CEMETERY (always unlocked)
        TextButton villageBtn = UiFactory.makeButton("VILLAGE\nCEMETERY", rectStyle, cardW, cardH);
        villageBtn.setPosition(cardX[0], cardY);
        villageBtn.setColor(gold);
        villageBtn.getLabel().setColor(dark);
        villageBtn.getLabel().setAlignment(Align.center);
        villageBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.selectedLevel = Constants.LEVEL_VILLAGE;
                Gdx.app.getPreferences(Constants.PREFS_NAME)
                        .putInteger(Constants.PREF_SELECTED_LVL, Constants.LEVEL_VILLAGE).flush();
                game.setScreen(new GameScreen(game));
            }
        });
        stage.addActor(villageBtn);

        // HAUNTED MANSION
        TextButton mansionBtn = UiFactory.makeButton(
                mansionUnlocked ? "HAUNTED\nMANSION" : "HAUNTED\nMANSION\n[LOCKED]",
                rectStyle, cardW, cardH);
        mansionBtn.setPosition(cardX[1], cardY);
        mansionBtn.setColor(mansionUnlocked ? accent : locked);
        mansionBtn.getLabel().setColor(mansionUnlocked ? dark : Color.LIGHT_GRAY);
        mansionBtn.getLabel().setAlignment(Align.center);
        mansionBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                if (mansionUnlocked) {
                    playClick();
                    game.selectedLevel = Constants.LEVEL_MANSION;
                    Gdx.app.getPreferences(Constants.PREFS_NAME)
                            .putInteger(Constants.PREF_SELECTED_LVL, Constants.LEVEL_MANSION).flush();
                    game.setScreen(new GameScreen(game));
                } else {
                    playBack();
                    showUnlockHint(200);
                }
            }
        });
        stage.addActor(mansionBtn);

        // ANCIENT CRYPT
        TextButton cryptBtn = UiFactory.makeButton(
                cryptUnlocked ? "ANCIENT\nCRYPT" : "ANCIENT\nCRYPT\n[LOCKED]",
                rectStyle, cardW, cardH);
        cryptBtn.setPosition(cardX[2], cardY);
        cryptBtn.setColor(cryptUnlocked ? Color.valueOf(Constants.COLOR_DANGER) : locked);
        cryptBtn.getLabel().setColor(cryptUnlocked ? Color.WHITE : Color.LIGHT_GRAY);
        cryptBtn.getLabel().setAlignment(Align.center);
        cryptBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                if (cryptUnlocked) {
                    playClick();
                    game.selectedLevel = Constants.LEVEL_CRYPT;
                    Gdx.app.getPreferences(Constants.PREFS_NAME)
                            .putInteger(Constants.PREF_SELECTED_LVL, Constants.LEVEL_CRYPT).flush();
                    game.setScreen(new GameScreen(game));
                } else {
                    playBack();
                    showUnlockHint(500);
                }
            }
        });
        stage.addActor(cryptBtn);

        // Unlock hints below locked cards
        Label.LabelStyle hintStyle = new Label.LabelStyle(game.fontSmall, Color.valueOf(Constants.COLOR_FLASH));
        if (!mansionUnlocked) {
            Label hint = new Label("Score " + Constants.UNLOCK_MANSION_SCORE + "+ to\nunlock", hintStyle);
            hint.setPosition(cardX[1], cardY - 50f);
            hint.setAlignment(Align.center);
            hint.setWidth(cardW);
            stage.addActor(hint);
        }
        if (!cryptUnlocked) {
            Label hint = new Label("Score " + Constants.UNLOCK_CRYPT_SCORE + "+ to\nunlock", hintStyle);
            hint.setPosition(cardX[2], cardY - 50f);
            hint.setAlignment(Align.center);
            hint.setWidth(cardW);
            stage.addActor(hint);
        }

        // Best score display
        Label.LabelStyle scoreStyle = new Label.LabelStyle(game.fontSmall, gold);
        Label scoreLbl = new Label("BEST: " + highScore, scoreStyle);
        scoreLbl.setPosition((Constants.WORLD_WIDTH - 200f) / 2f, 330f);
        scoreLbl.setAlignment(Align.center);
        scoreLbl.setWidth(200f);
        stage.addActor(scoreLbl);

        // BACK button — libgdxY = 854 - 20 - 44 = 790
        TextButton backBtn = UiFactory.makeButton("BACK", roundStyle,
                Constants.BTN_W_SMALL, Constants.BTN_H_SMALL);
        backBtn.setPosition(20f, 790f);
        backBtn.setColor(accent);
        backBtn.getLabel().setColor(dark);
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playBack();
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(backBtn);

        // HOW TO PLAY button — top-right corner
        TextButton howToBtn = UiFactory.makeButton("?", roundStyle,
                Constants.BTN_ROUND, Constants.BTN_ROUND);
        howToBtn.setPosition(Constants.WORLD_WIDTH - Constants.BTN_ROUND - 20f, 790f);
        howToBtn.setColor(gold);
        howToBtn.getLabel().setColor(dark);
        howToBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(new TutorialScreen(game));
            }
        });
        stage.addActor(howToBtn);
    }

    private void showUnlockHint(int needed) {
        // Just play an error sound — label already shown statically
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_button_back.ogg", Sound.class).play(1.0f);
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

    private void playClick() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_button_click.ogg", Sound.class).play(1.0f);
    }

    private void playBack() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_button_back.ogg", Sound.class).play(1.0f);
    }

    @Override public void show() {
        registerInput();
        game.playMusic("sounds/music/music_menu.ogg");
    }

    @Override public void render(float delta) {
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

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}
    @Override public void dispose() { stage.dispose(); }
}
