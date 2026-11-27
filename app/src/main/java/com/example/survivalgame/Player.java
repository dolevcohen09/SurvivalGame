package com.example.survivalgame;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public class Player {

    private float x;
    private float y;
    private float radius = 35;
    private float speed = 400;

    private int maxHealth = 100;
    private int health = maxHealth;


    private Paint paint = new Paint();

    public Player(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void draw(Canvas canvas) {
        paint.setColor(Color.BLUE);
        canvas.drawCircle(x, y, radius, paint);
    }

    public void move(float dx, float dy, float deltaTime, int width, int height) {
        x += dx * speed * deltaTime;
        y += dy * speed * deltaTime;

        x = Math.max(radius, Math.min(x, width - radius));
        y = Math.max(radius, Math.min(y, height - radius));
    }


    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void increaseSpeed(float amount) {
        speed += amount;
    }

    public void heal(int amount){
        this.health = Math.min(this.health + amount, this.maxHealth);
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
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

    public int getHealth() {
        return health;
    }

    public float getRadius() {
        return radius;
    }

}