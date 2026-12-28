package com.mixfa.freq_wars.internal.logic.rendering;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;

import java.util.ArrayList;
import java.util.List;

/** Brief world-space hit confirmations for player attacks. */
public final class FloatingCombatText implements Disposable {
    private static final float LIFETIME = 0.9f;
    private static final float RISE = 18f;

    private record Popup(float x, float y, float damage, boolean disabled, float createdAt) {}

    private final List<Popup> popups = new ArrayList<>();
    private final BitmapFont font = new BitmapFont();
    private final GlyphLayout layout = new GlyphLayout();
    private final GameEvents.Subscription hitSubscription;
    private float elapsed;

    public FloatingCombatText(GameEvents events) {
        hitSubscription = events.subscribe(GameEvent.WeaponHit.class, hit ->
            popups.add(new Popup(hit.x(), hit.y(), hit.damage(), hit.disabled(), elapsed)));
    }

    public void render(SpriteBatch batch, OrthographicCamera camera) {
        elapsed += Gdx.graphics.getDeltaTime();
        popups.removeIf(popup -> elapsed - popup.createdAt() >= LIFETIME);
        if (popups.isEmpty()) return;

        float scale = MathUtils.clamp(1f / Math.max(camera.zoom, 0.01f), 0.5f, 2f);
        font.getData().setScale(scale);
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        try {
            for (Popup popup : popups) {
                float progress = MathUtils.clamp((elapsed - popup.createdAt()) / LIFETIME, 0f, 1f);
                float alpha = 1f - progress;
                String label = "-" + Math.round(popup.damage()) + (popup.disabled() ? "  DISABLED" : "");
                font.setColor(popup.disabled() ? 1f : 0.55f,
                    popup.disabled() ? 0.38f : 0.93f,
                    popup.disabled() ? 0.32f : 1f,
                    alpha);
                layout.setText(font, label);
                font.draw(batch, layout, popup.x() - layout.width / 2f,
                    popup.y() + RISE * progress);
            }
        } finally {
            font.setColor(1f, 1f, 1f, 1f);
            font.getData().setScale(1f);
            batch.end();
        }
    }

    @Override
    public void dispose() {
        hitSubscription.close();
        popups.clear();
        font.dispose();
    }
}
