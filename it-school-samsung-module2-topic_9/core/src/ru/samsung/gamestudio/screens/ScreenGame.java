package ru.samsung.gamestudio.screens;

import static ru.samsung.gamestudio.MyGdxGame.SCR_HEIGHT;
import static ru.samsung.gamestudio.MyGdxGame.SCR_WIDTH;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.ScreenUtils;

import ru.samsung.gamestudio.characters.Bird;
import ru.samsung.gamestudio.components.MovingBackground;
import ru.samsung.gamestudio.MyGdxGame;
import ru.samsung.gamestudio.components.PointCounter;
import ru.samsung.gamestudio.components.Starfield;
import ru.samsung.gamestudio.characters.Tube;

public class ScreenGame implements Screen {

    final int pointCounterMarginTop = 60;
    final int pointCounterMarginRight = 400;

    MyGdxGame myGdxGame;

    Bird bird;
    PointCounter pointCounter;
    MovingBackground background;
    Starfield starfield;
    ShapeRenderer shapeRenderer;

    BitmapFont scorePopupFont;

    int tubeCount = 3;
    Tube[] tubes;

    int gamePoints;
    boolean isGameOver;
    int lastDifficultyPoints;

    float shakeTime;
    float scorePopupTime;
    int scorePopupX;
    int scorePopupY;

    public ScreenGame(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;

        initTubes();
        background = new MovingBackground("backgrounds/game_bg.png");
        starfield = new Starfield(110);
        shapeRenderer = new ShapeRenderer();
        bird = new Bird(20, SCR_HEIGHT / 2, 10, 250, 200);
        pointCounter = new PointCounter(SCR_WIDTH - pointCounterMarginRight, SCR_HEIGHT - pointCounterMarginTop);

        scorePopupFont = new BitmapFont();
        scorePopupFont.getData().setScale(2.4f);
        scorePopupFont.setColor(1f, 0.95f, 0.35f, 1f);
    }


    @Override
    public void show() {
        gamePoints = 0;
        isGameOver = false;
        lastDifficultyPoints = -1;
        shakeTime = 0f;
        scorePopupTime = 0f;
        bird.setY(SCR_HEIGHT / 2);
        myGdxGame.camera.position.set(SCR_WIDTH / 2f, SCR_HEIGHT / 2f, 0f);
        initTubes();
    }

    @Override
    public void render(float delta) {

        if (isGameOver) {
            myGdxGame.screenRestart.gamePoints = gamePoints;
            myGdxGame.camera.position.set(SCR_WIDTH / 2f, SCR_HEIGHT / 2f, 0f);
            myGdxGame.setScreen(myGdxGame.screenRestart);
            return;
        }

        if (Gdx.input.justTouched()) {
            bird.onClick();
        }

        applyDifficultyIfNeeded();

        float scrollMult = tubes[0].getSpeed() / 10f;

        background.move();
        starfield.update(delta, scrollMult);
        bird.fly();

        if (!bird.isInField()) {
            isGameOver = true;
        }
        for (Tube tube : tubes) {
            tube.move();
            if (tube.isHit(bird)) {
                isGameOver = true;
            } else if (tube.needAddPoint(bird)) {
                gamePoints += 1;
                tube.setPointReceived();
                shakeTime = Math.max(shakeTime, 0.14f);
                scorePopupTime = 0.55f;
                scorePopupX = bird.getX() + bird.getWidth() + 8;
                scorePopupY = bird.getY() + bird.getHeight() / 2;
            }
        }

        if (shakeTime > 0f) {
            shakeTime -= delta;
            float mag = shakeTime * 36f;
            float ox = (MathUtils.random() - 0.5f) * 2f * mag;
            float oy = (MathUtils.random() - 0.5f) * 2f * mag;
            myGdxGame.camera.position.set(SCR_WIDTH / 2f + ox, SCR_HEIGHT / 2f + oy, 0f);
        } else {
            myGdxGame.camera.position.set(SCR_WIDTH / 2f, SCR_HEIGHT / 2f, 0f);
        }

        if (scorePopupTime > 0f) {
            scorePopupTime -= delta;
        }

        ScreenUtils.clear(0.04f, 0.06f, 0.12f, 1f);
        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        shapeRenderer.setProjectionMatrix(myGdxGame.camera.combined);

        myGdxGame.batch.begin();
        background.draw(myGdxGame.batch);
        myGdxGame.batch.end();

        starfield.draw(shapeRenderer, myGdxGame.camera.combined);

        myGdxGame.batch.begin();
        bird.draw(myGdxGame.batch);
        for (Tube tube : tubes) tube.draw(myGdxGame.batch);

        if (scorePopupTime > 0f) {
            float t = 1f - scorePopupTime / 0.55f;
            float rise = t * 52f;
            float a = MathUtils.clamp(1f - t * 1.15f, 0f, 1f);
            scorePopupFont.setColor(1f, 0.92f, 0.28f, a);
            scorePopupFont.draw(myGdxGame.batch, "+1", scorePopupX, scorePopupY + rise);
            scorePopupFont.setColor(1f, 0.95f, 0.35f, 1f);
        }

        pointCounter.draw(myGdxGame.batch, gamePoints);

        myGdxGame.batch.end();
    }

    @Override
    public void resize(int width, int height) {

    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {
        bird.dispose();
        background.dispose();
        pointCounter.dispose();
        scorePopupFont.dispose();
        shapeRenderer.dispose();
        for (int i = 0; i < tubeCount; i++) {
            tubes[i].dispose();
        }
    }

    void initTubes() {
        tubes = new Tube[tubeCount];
        for (int i = 0; i < tubeCount; i++) {
            tubes[i] = new Tube(tubeCount, i);
        }
    }

    void applyDifficultyIfNeeded() {
        if (lastDifficultyPoints == gamePoints) return;
        lastDifficultyPoints = gamePoints;

        int speed = 10 + gamePoints / 5;
        if (speed > 25) speed = 25;

        int gapHeight = 400 - gamePoints * 6;
        if (gapHeight < 220) gapHeight = 220;

        for (Tube tube : tubes) {
            tube.setDifficulty(speed, gapHeight);
        }
    }

}
