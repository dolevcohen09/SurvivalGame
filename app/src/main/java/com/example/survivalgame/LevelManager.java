package com.example.survivalgame;

import java.util.ArrayList;

public class LevelManager {

    private int level = 1;

    public ArrayList<Enemy> createEnemies(int width, int height) {

        ArrayList<Enemy> enemies = new ArrayList<>();

        for (int i = 0; i < getEnemyCount(); i++) {

            int row = i / 4;
            int column = i % 4;

            float x = width * (column + 1) / 5f;
            float y = height * (0.15f + row * 0.15f);

            Enemy enemy = new Enemy(
                    x,
                    y,
                    getEnemySpeed(),
                    getEnemyHealth()
            );

            enemies.add(enemy);
        }

        return enemies;
    }



    public int getLevel() {
        return level;
    }

    public void nextLevel() {
        level++;
    }

    public int getEnemyCount(){
        return Math.min(level + 2, 8);
    }

    public int getEnemyHealth(){
        return level * 10 + 40;
    }

    public float getEnemySpeed(){
        return level * 10 + 150;
    }


}