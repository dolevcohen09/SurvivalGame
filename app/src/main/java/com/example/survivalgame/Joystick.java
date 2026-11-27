package com.example.survivalgame;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Joystick {

    private float centerX, centerY;
    private float dx, dy;

    private float radius = 100;
    private boolean active = false;

    private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public void start(float x, float y) {
        centerX = x;
        centerY = y;

        dx = 0;
        dy = 0;

        active = true;
    }

    public void update(float x, float y) {

        if (!active)
            return;

        float distanceX = x - centerX;
        float distanceY = y - centerY;

        float distance = (float) Math.sqrt(distanceX * distanceX + distanceY * distanceY);

        float scale = Math.max(radius, distance);

        dx = distanceX / scale;
        dy = distanceY / scale;
    }

    public void stop() {
        active = false;

        dx = 0;
        dy = 0;
    }

    public void draw(Canvas canvas) {

        if (!active)
            return;

        // Outer circle
        paint.setColor(Color.argb(80, 0, 0, 0));

        canvas.drawCircle(
                centerX, centerY, radius, paint
        );

        // Inner circle
        paint.setColor(Color.argb(180, 255, 255, 255));

        canvas.drawCircle(
                centerX + dx * radius,
                centerY + dy * radius,
                radius / 3,
                paint
        );
    }

    public float getDx() {
        return dx;
    }

    public float getDy() {
        return dy;
    }

    public boolean isMoving() {
        return dx != 0 || dy != 0;
    }
}