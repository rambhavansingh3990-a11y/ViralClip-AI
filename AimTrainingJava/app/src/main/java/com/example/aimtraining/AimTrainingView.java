package com.example.aimtraining;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.Random;

public class AimTrainingView extends View {
    public interface OnScoreChangedListener { void onScoreChanged(int hits); }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private float targetX = 0, targetY = 0, targetRadius = 25;
    private float aimX = 0, aimY = 0;
    private float velocityX = 2.2f, velocityY = 1.6f;
    private int hits = 0, smoothness = 50, practiceFov = 75;
    private boolean aimAssistEnabled = true, headOnly = false;
    private boolean initialized = false, running = true;
    private OnScoreChangedListener scoreListener;
    private long lastFrame = 0;

    public AimTrainingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public void setOnScoreChangedListener(OnScoreChangedListener listener) { scoreListener = listener; }
    public void setAimAssistEnabled(boolean enabled) { aimAssistEnabled = enabled; invalidate(); }
    public void setHeadOnly(boolean enabled) { headOnly = enabled; invalidate(); }
    public void setSmoothness(int value) { smoothness = value; }
    public void setPracticeFov(int value) { practiceFov = value; }
    public void pause() { running = false; }
    public void resume() { running = true; lastFrame = 0; invalidate(); }

    public void resetTraining() {
        hits = 0;
        if (scoreListener != null) scoreListener.onScoreChanged(hits);
        initialized = false;
        invalidate();
    }

    private void initTarget() {
        targetX = getWidth() * (0.25f + random.nextFloat() * 0.5f);
        targetY = getHeight() * (0.25f + random.nextFloat() * 0.5f);
        aimX = getWidth() / 2f;
        aimY = getHeight() / 2f;
        initialized = true;
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        if (!initialized) initTarget();

        paint.setColor(0xFF0D1727);
        canvas.drawRoundRect(new RectF(0, 0, w, h), 18, 18, paint);

        paint.setColor(0xFF1B2A40);
        paint.setStrokeWidth(1);
        for (int x = 20; x < w; x += 32) canvas.drawLine(x, 0, x, h, paint);
        for (int y = 20; y < h; y += 32) canvas.drawLine(0, y, w, y, paint);

        float fovRadius = Math.min(w, h) * (practiceFov / 220f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        paint.setColor(0x5536DDF5);
        canvas.drawCircle(w / 2f, h / 2f, fovRadius, paint);
        paint.setStyle(Paint.Style.FILL);

        if (running) {
            long now = System.currentTimeMillis();
            float dt = lastFrame == 0 ? 0.016f : Math.min(0.04f, (now - lastFrame) / 1000f);
            lastFrame = now;
            targetX += velocityX * dt * 60f;
            targetY += velocityY * dt * 60f;
            if (targetX < 35 || targetX > w - 35) velocityX *= -1;
            if (targetY < 35 || targetY > h - 35) velocityY *= -1;
            targetX = clamp(targetX, 35, w - 35);
            targetY = clamp(targetY, 35, h - 35);
        }

        paint.setColor(0xFFFB5263);
        canvas.drawCircle(targetX, targetY, targetRadius, paint);
        paint.setColor(0xFFFFD166);
        canvas.drawCircle(targetX, targetY - targetRadius * 0.48f, targetRadius * 0.42f, paint);
        paint.setColor(0xFFFFFFFF);
        paint.setTextSize(11);
        canvas.drawText(headOnly ? "HEAD TARGET" : "PRACTICE TARGET", 12, 22, paint);

        float desiredX = targetX, desiredY = targetY;
        if (aimAssistEnabled && distance(w / 2f, h / 2f, targetX, targetY) < fovRadius) {
            float factor = 0.025f + (smoothness / 100f) * 0.22f;
            aimX += (desiredX - aimX) * factor;
            aimY += (desiredY - aimY) * factor;
        } else {
            aimX += (w / 2f - aimX) * 0.08f;
            aimY += (h / 2f - aimY) * 0.08f;
        }
        paint.setColor(0xFF00E5FF);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f);
        canvas.drawCircle(aimX, aimY, 13, paint);
        canvas.drawLine(aimX - 21, aimY, aimX - 7, aimY, paint);
        canvas.drawLine(aimX + 7, aimY, aimX + 21, aimY, paint);
        canvas.drawLine(aimX, aimY - 21, aimX, aimY - 7, paint);
        canvas.drawLine(aimX, aimY + 7, aimX, aimY + 21, paint);
        paint.setStyle(Paint.Style.FILL);

        paint.setColor(0xFFB9C9DD);
        paint.setTextSize(12);
        canvas.drawText("TAP TARGET TO SCORE", 12, h - 14, paint);

        if (running) postInvalidateDelayed(16);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float tx = targetX, ty = headOnly ? targetY - targetRadius * 0.48f : targetY;
            float radius = headOnly ? targetRadius * 0.55f : targetRadius + 10;
            if (distance(event.getX(), event.getY(), tx, ty) <= radius) {
                hits++;
                if (scoreListener != null) scoreListener.onScoreChanged(hits);
                targetX = random.nextFloat() * Math.max(1, getWidth() - 80) + 40;
                targetY = random.nextFloat() * Math.max(1, getHeight() - 80) + 40;
                velocityX = (random.nextBoolean() ? 1 : -1) * (1.5f + random.nextFloat() * 2.5f);
                velocityY = (random.nextBoolean() ? 1 : -1) * (1.5f + random.nextFloat() * 2.5f);
                invalidate();
            }
            return true;
        }
        return true;
    }

    private float distance(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2, dy = y1 - y2;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }
    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
