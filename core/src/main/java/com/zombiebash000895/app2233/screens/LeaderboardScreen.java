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

public class LeaderboardScreen implements Screen {

    private static final String BG = "ui/leaderboard.png";

    private final MainGame game;
    private Stage stage;
    private StretchViewport viewport;

    public LeaderboardScreen(MainGame game) {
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

    // ─────────────────────────────────────────────────────────────────────────
    // Static helpers — save/load top-10 scores in SharedPreferences
    // ─────────────────────────────────────────────────────────────────────────

    /** Insert score into top-10 list stored in SharedPreferences. */
    public static void addScore(int newScore) {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int[] scores = loadScores(prefs);

        // Insertion sort into the array
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            if (newScore > scores[i]) {
                // Shift lower scores down
                for (int j = Constants.LEADERBOARD_SIZE - 1; j > i; j--) {
                    scores[j] = scores[j - 1];
                }
                scores[i] = newScore;
                break;
            }
        }

        // Persist
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            prefs.putInteger(Constants.PREF_LB_SCORE + i, scores[i]);
        }
        prefs.flush();
    }

    private static int[] loadScores(Preferences prefs) {
        int[] scores = new int[Constants.LEADERBOARD_SIZE];
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            scores[i] = prefs.getInteger(Constants.PREF_LB_SCORE + i, 0);
        }
        return scores;
    }

    // ─────────────────────────────────────────────────────────────────────────

    private void buildUI() {
        TextButton.TextButtonStyle roundStyle = UiFactory.makeRoundStyle(game.manager, game.fontBody);
        Label.LabelStyle titleStyle  = new Label.LabelStyle(game.fontTitle, Color.valueOf(Constants.COLOR_PRIMARY));
        Label.LabelStyle rankStyle   = new Label.LabelStyle(game.fontBody,  Color.valueOf(Constants.COLOR_PRIMARY));
        Label.LabelStyle scoreStyle  = new Label.LabelStyle(game.fontBody,  Color.valueOf(Constants.COLOR_ACCENT));
        Label.LabelStyle emptyStyle  = new Label.LabelStyle(game.fontSmall, Color.GRAY);

        // LEADERBOARD title — libgdxY = 854 - 50 - 60 = 744
        Label titleLbl = new Label("LEADERBOARD", titleStyle);
        titleLbl.setSize(360f, 60f);
        titleLbl.setPosition((Constants.WORLD_WIDTH - 360f) / 2f, 744f);
        titleLbl.setAlignment(Align.center);
        stage.addActor(titleLbl);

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

        // Score rows
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int[] scores = loadScores(prefs);

        // 10 rows: starting at libgdxY=680, each row 48px tall
        float startY   = 680f;
        float rowH     = 48f;
        float rowGap   = 4f;

        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            float rowY = startY - i * (rowH + rowGap);

            // Rank
            Label rankLbl = new Label("#" + (i + 1), rankStyle);
            rankLbl.setPosition(30f, rowY);
            rankLbl.setSize(40f, rowH);
            rankLbl.setAlignment(Align.left | Align.center);
            stage.addActor(rankLbl);

            // Score value (or dashes if no entry)
            String scoreText = scores[i] > 0 ? String.valueOf(scores[i]) : "---";
            Label.LabelStyle entryStyle = scores[i] > 0 ? scoreStyle : emptyStyle;
            Label scoreLbl = new Label(scoreText, entryStyle);
            scoreLbl.setPosition(Constants.WORLD_WIDTH - 150f, rowY);
            scoreLbl.setSize(120f, rowH);
            scoreLbl.setAlignment(Align.right | Align.center);
            stage.addActor(scoreLbl);

            // Gold tint for top 3
            if (i == 0 && scores[i] > 0) {
                rankLbl.setStyle(new Label.LabelStyle(game.fontBody, Color.valueOf(Constants.COLOR_PRIMARY)));
                scoreLbl.setStyle(new Label.LabelStyle(game.fontBody, Color.valueOf(Constants.COLOR_PRIMARY)));
            }
        }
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
