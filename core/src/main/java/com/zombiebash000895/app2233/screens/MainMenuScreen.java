package com.zombiebash000895.app2233.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.zombiebash000895.app2233.Constants;
import com.zombiebash000895.app2233.MainGame;
import com.zombiebash000895.app2233.UiFactory;

public class MainMenuScreen implements Screen {

    private static final String BG = "backgrounds/menu/background-1_background-1.png";

    private final MainGame game;
    private Stage stage;
    private StretchViewport viewport;

    public MainMenuScreen(MainGame game) {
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

        // Title label
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, Color.valueOf(Constants.COLOR_PRIMARY));
        Label titleLabel = new Label("ZOMBIE BASH", titleStyle);
        titleLabel.setSize(380f, 90f);
        titleLabel.setPosition((Constants.WORLD_WIDTH - 380f) / 2f, 854f - 180f - 90f); // libgdxY=584
        titleLabel.setAlignment(com.badlogic.gdx.utils.Align.center);
        stage.addActor(titleLabel);

        // PLAY button — libgdxY = 854 - 310 - 64 = 480
        TextButton playBtn = UiFactory.makeButton("PLAY", rectStyle, Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        playBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 480f);
        playBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        playBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        playBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                playClick();
                game.setScreen(new GraveyardSelectScreen(game));
            }
        });
        stage.addActor(playBtn);

        // GRAVEYARD SELECT button — libgdxY = 854 - 394 - 56 = 404
        TextButton graveyardBtn = UiFactory.makeButton("GRAVEYARD SELECT", rectStyle,
                Constants.BTN_W_STD, Constants.BTN_H_STD);
        graveyardBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_STD) / 2f, 404f);
        graveyardBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        graveyardBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        graveyardBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                playClick();
                game.setScreen(new GraveyardSelectScreen(game));
            }
        });
        stage.addActor(graveyardBtn);

        // LEADERBOARD button — libgdxY = 854 - 462 - 56 = 336
        TextButton leaderBtn = UiFactory.makeButton("LEADERBOARD", rectStyle,
                Constants.BTN_W_STD, Constants.BTN_H_STD);
        leaderBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_STD) / 2f, 336f);
        leaderBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        leaderBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        leaderBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                playClick();
                game.setScreen(new LeaderboardScreen(game));
            }
        });
        stage.addActor(leaderBtn);

        // SETTINGS button — libgdxY = 854 - 530 - 56 = 268
        TextButton settingsBtn = UiFactory.makeButton("SETTINGS", rectStyle,
                Constants.BTN_W_STD, Constants.BTN_H_STD);
        settingsBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_STD) / 2f, 268f);
        settingsBtn.setColor(Color.valueOf(Constants.COLOR_ACCENT));
        settingsBtn.getLabel().setColor(Color.WHITE);
        settingsBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                playClick();
                game.setScreen(new SettingsScreen(game));
            }
        });
        stage.addActor(settingsBtn);

        // BOSS GUIDE button — libgdxY = 854 - 598 - 56 = 200
        TextButton bossBtn = UiFactory.makeButton("BOSS GUIDE", rectStyle,
                Constants.BTN_W_STD, Constants.BTN_H_STD);
        bossBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_STD) / 2f, 200f);
        bossBtn.setColor(Color.valueOf(Constants.COLOR_DANGER));
        bossBtn.getLabel().setColor(Color.WHITE);
        bossBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                playClick();
                game.setScreen(new BossGuideScreen(game));
            }
        });
        stage.addActor(bossBtn);
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(new com.badlogic.gdx.InputMultiplexer(
            stage,
            new com.badlogic.gdx.InputAdapter() {
                @Override public boolean keyDown(int keycode) {
                    if (keycode == Input.Keys.BACK) {
                        Gdx.app.exit();
                        return true;
                    }
                    return false;
                }
            }
        ));
    }

    private void playClick() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_button_click.ogg",
                com.badlogic.gdx.audio.Sound.class).play(1.0f);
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
