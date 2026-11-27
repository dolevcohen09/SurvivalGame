package com.example.survivalgame;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Bullet {

    private float x;
    private float y;

    private float dx;
    private float dy;

    private float speed = 800;
    private float radius = 10;

    private int damage;

    private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public Bullet(float x, float y, float dx, float dy, int damage) {
        this.x = x;
        this.y = y;
        this.dx = dx;
        this.dy = dy;
        this.damage = damage;
    }

    public void draw(Canvas canvas) {
        paint.setColor(Color.YELLOW);
        canvas.drawCircle(x, y, radius, paint);
    }

    public void update(float deltaTime) {
        x += dx * speed * deltaTime;
        y += dy * speed * deltaTime;
    }


    public boolean isOutOfBounds(int width, int height) {
        return x + radius > width || x - radius < 0 || y - radius > height || y + radius < 0;
    }


    public boolean bulletHit(Enemy enemy) {

        float dx = enemy.getX() - this.x;
        float dy = enemy.getY() - this.y;

        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        float radiusSum = this.radius + enemy.getRadius();

        if (distance <= radiusSum) {
            return true;
        }

        return false;
    }

    public int getDamage() {
        return damage;
    }
}


