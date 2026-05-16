package ru.samsung.gamestudio.components;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.MathUtils;

import ru.samsung.gamestudio.MyGdxGame;

/**
 * Медленно дрейфующие звёзды поверх фона (без влияния на геймплей).
 */
public class Starfield {

    private static class Star {
        float x;
        float y;
        float radius;
        float speed;
        float phase;
    }

    private final Star[] stars;

    public Starfield(int count) {
        stars = new Star[count];
        for (int i = 0; i < count; i++) {
            Star s = new Star();
            respawn(s, true);
            stars[i] = s;
        }
    }

    private void respawn(Star s, boolean scatterWide) {
        if (scatterWide) {
            s.x = MathUtils.random(0f, MyGdxGame.SCR_WIDTH * 2f);
        } else {
            s.x = MyGdxGame.SCR_WIDTH + MathUtils.random(0f, MyGdxGame.SCR_WIDTH * 0.5f);
        }
        s.y = MathUtils.random(0f, MyGdxGame.SCR_HEIGHT);
        s.radius = MathUtils.random(0.8f, 2.4f);
        s.speed = MathUtils.random(18f, 55f);
        s.phase = MathUtils.random(0f, MathUtils.PI2);
    }

    public void update(float delta, float worldSpeedMultiplier) {
        float mult = MathUtils.clamp(worldSpeedMultiplier, 0.85f, 1.35f);
        for (Star s : stars) {
            s.x -= s.speed * delta * mult;
            s.phase += delta * 2.2f;
            if (s.x < -12f) {
                respawn(s, false);
            }
        }
    }

    public void draw(ShapeRenderer shapes, Matrix4 projection) {
        shapes.setProjectionMatrix(projection);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (Star s : stars) {
            float twinkle = 0.35f + 0.65f * (0.5f + 0.5f * MathUtils.sin(s.phase));
            shapes.setColor(1f, 1f, 1f, 0.22f * twinkle);
            shapes.circle(s.x, s.y, s.radius);
        }
        shapes.end();
    }
}
