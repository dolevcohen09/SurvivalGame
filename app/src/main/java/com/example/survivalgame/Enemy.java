package com.example.survivalgame;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Enemy {

    private float x;
    private float y;
    private float radius = 30;
    private float speed;
    private int health;

    private int maxHealth;

    private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public Enemy(float x, float y, float speed, int health) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.health = health;
        this.maxHealth = health;
    }

    public void draw(Canvas canvas) {
        paint.setColor(Color.RED);
        canvas.drawCircle(x, y, radius, paint);

        drawHealthBar(canvas);
    }


    public void update(float deltaTime, Player player) {

        float dx = player.getX() - this.x;
        float dy = player.getY() - this.y;

        float distance = (float) Math.sqrt(dx * dx + dy * dy);  //Calculate the distance

        if (distance <= 0) {  // Check that distance is not zero
            return;
        }

        dx = dx / distance;
        dy = dy / distance;

        this.x += dx * speed * deltaTime;
        this.y += dy * speed * deltaTime;

    }


    public boolean hitsPlayer(Player player) { // Check if enemy hits player (collision detection) need to add enemy shot player

        float dx = player.getX() - this.x;
        float dy = player.getY() - this.y;

        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        float radiusSum = this.radius + player.getRadius();

        if (distance <= radiusSum) {
            return true;
        }

        return false;
    }

    private void drawHealthBar(Canvas canvas) {

        float barWidth = radius * 2;
        float barHeight = 8;

        float left = x - radius;
        float top = y - radius - 15;

        float healthPercent = (float) health / maxHealth;

        paint.setColor(Color.BLACK);

        canvas.drawRect(left, top, left + barWidth, top + barHeight, paint);

        paint.setColor(Color.GREEN);

        canvas.drawRect(left, top, left + barWidth * healthPercent, top + barHeight, paint);
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getRadius() {
        return radius;
    }

    public void takeDamage(int damage) {
        health -= damage;

        if (health < 0) {
            health = 0;
        }
    }

    public boolean isDead() {
        return health <= 0;
    }
}