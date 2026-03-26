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

public class GameOverScreen implements Screen {

    private static final String BG = "ui/game_over.png";

    private final MainGame game;
    private final int score;
    private final int extra;   // e.g. combo count — passed through for future use

    private Stage stage;
    private StretchViewport viewport;

    public GameOverScreen(MainGame game, int score, int extra) {
        this.game  = game;
        this.score = score;
        this.extra = extra;

        // Save to leaderboard and update personal best
        LeaderboardScreen.addScore(score);
        saveHighScore(score);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage = new Stage(viewport, game.batch);

        buildUI();
        registerInput();

        game.playMusicOnce("sounds/music/music_game_over.ogg");
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_game_over.ogg", Sound.class).play(1.0f);
    }

    private void saveHighScore(int s) {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int current = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);
        if (s > current) {
            prefs.putInteger(Constants.PREF_HIGH_SCORE, s);
            prefs.flush();
        }
    }

    private int getHighScore() {
        return Gdx.app.getPreferences(Constants.PREFS_NAME)
                .getInteger(Constants.PREF_HIGH_SCORE, 0);
    }

    private void buildUI() {
        TextButton.TextButtonStyle rectStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);

        // GAME OVER label — libgdxY = 854 - 160 - 80 = 614
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, Color.valueOf(Constants.COLOR_DANGER));
        Label gameOverLbl = new Label("GAME OVER", titleStyle);
        gameOverLbl.setSize(340f, 80f);
        gameOverLbl.setPosition((Constants.WORLD_WIDTH - 340f) / 2f, 614f);
        gameOverLbl.setAlignment(Align.center);
        stage.addActor(gameOverLbl);

        // SCORE label — libgdxY = 854 - 270 - 50 = 534
        Label.LabelStyle scoreStyle = new Label.LabelStyle(game.fontScore, Color.valueOf(Constants.COLOR_PRIMARY));
        Label scoreLbl = new Label("SCORE: " + score, scoreStyle);
        scoreLbl.setSize(260f, 50f);
        scoreLbl.setPosition((Constants.WORLD_WIDTH - 260f) / 2f, 534f);
        scoreLbl.setAlignment(Align.center);
        stage.addActor(scoreLbl);

        // HIGH SCORE label — libgdxY = 854 - 330 - 44 = 480
        Label.LabelStyle bodyStyle = new Label.LabelStyle(game.fontBody, Color.valueOf(Constants.COLOR_ACCENT));
        Label highScoreLbl = new Label("BEST: " + getHighScore(), bodyStyle);
        highScoreLbl.setSize(260f, 44f);
        highScoreLbl.setPosition((Constants.WORLD_WIDTH - 260f) / 2f, 480f);
        highScoreLbl.setAlignment(Align.center);
        stage.addActor(highScoreLbl);

        // PLAY AGAIN button — libgdxY = 854 - 460 - 64 = 330
        TextButton retryBtn = UiFactory.makeButton("PLAY AGAIN", rectStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        retryBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 330f);
        retryBtn.setColor(Color.valueOf(Constants.COLOR_PRIMARY));
        retryBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        retryBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                playClick();
                // Create a fresh game screen using the currently selected level
                int level = Gdx.app.getPreferences(Constants.PREFS_NAME)
                        .getInteger(Constants.PREF_SELECTED_LVL, Constants.LEVEL_VILLAGE);
                game.selectedLevel = level;
                game.setScreen(new GraveyardSelectScreen(game));
            }
        });
        stage.addActor(retryBtn);

        // MAIN MENU button — libgdxY = 854 - 544 - 56 = 254
        TextButton menuBtn = UiFactory.makeButton("MAIN MENU", rectStyle,
                Constants.BTN_W_STD, Constants.BTN_H_STD);
        menuBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_STD) / 2f, 254f);
        menuBtn.setColor(Color.valueOf(Constants.COLOR_ACCENT));
        menuBtn.getLabel().setColor(Color.valueOf(Constants.COLOR_BG));
        menuBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                playClick();
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(menuBtn);

        // LEADERBOARD button — libgdxY = 854 - 612 - 56 = 186
        TextButton leaderBtn = UiFactory.makeButton("LEADERBOARD", rectStyle,
                Constants.BTN_W_STD, Constants.BTN_H_STD);
        leaderBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_STD) / 2f, 186f);
        leaderBtn.setColor(Color.valueOf(Constants.COLOR_DANGER));
        leaderBtn.getLabel().setColor(Color.WHITE);
        leaderBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                playClick();
                game.setScreen(new LeaderboardScreen(game));
            }
        });
        stage.addActor(leaderBtn);
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(new com.badlogic.gdx.InputMultiplexer(
            stage,
            new com.badlogic.gdx.InputAdapter() {
                @Override public boolean keyDown(int keycode) {
                    if (keycode == Input.Keys.BACK) {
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

    @Override
    public void show() {
        registerInput();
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
