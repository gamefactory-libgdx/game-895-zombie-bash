package com.zombiebash000895.app2233.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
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

public class PauseScreen implements Screen {

    // Reuse menu background (no dedicated pause.png generated)
    private static final String BG = "backgrounds/menu/background-2_background-2.png";

    private final MainGame game;
    private final Screen   previousScreen;   // GameScreen instance to resume
    private Stage stage;
    private StretchViewport viewport;

    public PauseScreen(MainGame game, Screen previousScreen) {
        this.game           = game;
        this.previousScreen = previousScreen;

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage = new Stage(viewport, game.batch);

        buildUI();
        registerInput();
    }

    private void buildUI() {
        TextButton.TextButtonStyle rectStyle  = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle roundStyle = UiFactory.makeRoundStyle(game.manager, game.fontBody);

        Color gold   = Color.valueOf(Constants.COLOR_PRIMARY);
        Color accent = Color.valueOf(Constants.COLOR_ACCENT);
        Color danger = Color.valueOf(Constants.COLOR_DANGER);
        Color dark   = Color.valueOf(Constants.COLOR_BG);

        // PAUSED label — centered vertically
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, gold);
        Label pausedLbl = new Label("PAUSED", titleStyle);
        pausedLbl.setSize(360f, 80f);
        pausedLbl.setPosition((Constants.WORLD_WIDTH - 360f) / 2f, 580f);
        pausedLbl.setAlignment(Align.center);
        stage.addActor(pausedLbl);

        // RESUME button
        TextButton resumeBtn = UiFactory.makeButton("RESUME", rectStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        resumeBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 470f);
        resumeBtn.setColor(gold);
        resumeBtn.getLabel().setColor(dark);
        resumeBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(previousScreen);  // return to same GameScreen instance
            }
        });
        stage.addActor(resumeBtn);

        // RESTART button — creates a fresh GameScreen
        TextButton restartBtn = UiFactory.makeButton("RESTART", rectStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        restartBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 386f);
        restartBtn.setColor(accent);
        restartBtn.getLabel().setColor(dark);
        restartBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(new GameScreen(game));  // NEW instance — fresh state
            }
        });
        stage.addActor(restartBtn);

        // MAIN MENU button
        TextButton menuBtn = UiFactory.makeButton("MAIN MENU", rectStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        menuBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 302f);
        menuBtn.setColor(danger);
        menuBtn.getLabel().setColor(Color.WHITE);
        menuBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                playClick();
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(menuBtn);
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(new com.badlogic.gdx.InputMultiplexer(
            stage,
            new com.badlogic.gdx.InputAdapter() {
                @Override public boolean keyDown(int keycode) {
                    if (keycode == Input.Keys.BACK) {
                        // Back = resume
                        playClick();
                        game.setScreen(previousScreen);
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

    @Override public void show() {
        registerInput();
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
