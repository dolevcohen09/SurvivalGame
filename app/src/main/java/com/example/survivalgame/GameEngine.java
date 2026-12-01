package com.example.survivalgame;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import java.util.ArrayList;

public class GameEngine {

    private Player player;
    private Joystick joystick;

    private ArrayList<Enemy> enemies = new ArrayList<>();

    private ArrayList<Bullet> bullets = new ArrayList<>();
    private float shootCooldown = 0.5f;
    private float shootTimer = 0;

    private float damageCooldown = 1f;
    private float damageTimer = 0;

    private LevelManager levelManager = new LevelManager();
    private float levelClearTimer = 0;

    private int bulletDamage = 25;

    private Paint hudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private boolean choosingAbility = false;

    private AbilityManager abilityManager = new AbilityManager();

    private int projectileCount = 1;
    private float spreadAngle = 10f;

    private int width;
    private int height;

    private AbilitySelectionListener abilityListener;


    public interface AbilitySelectionListener {
        void onAbilitySelection(ArrayList<Ability> abilities);
    }


    public GameEngine(AbilitySelectionListener abilityListener) {

        this.abilityListener = abilityListener;

        joystick = new Joystick();
    }


    public void initialize(int w, int h) {

        this.width = w;
        this.height = h;

        if (player == null && w > 0 && h > 0) {

            player = new Player(w / 2f, h * 0.8f);

            enemies = levelManager.createEnemies(w, h);
        }
    }


    public void update(float deltaTime) {

        if (player == null || player.isDead() || choosingAbility)
            return;

        player.move(joystick.getDx(), joystick.getDy(), deltaTime, width, height);

        for (Enemy enemy : enemies) {
            if (enemy != null) {
                enemy.update(deltaTime, player);
            }
        }

        // TODO: move shoot timer and cooldown to player class
        shootTimer = Math.max(0, shootTimer - deltaTime);

        if (!enemies.isEmpty() && !joystick.isMoving() && shootTimer <= 0) {
            shoot();
            shootTimer = shootCooldown;
        }

        updateBullets(deltaTime);

        updatePlayerDamage(deltaTime);

        updateLevel(deltaTime);

    }


    public void draw(Canvas canvas) {

        // Draw game
        canvas.drawColor(Color.rgb(153, 170, 100));

        if (player != null) {
            player.draw(canvas);
        }

        for (Enemy enemy : enemies) {
            enemy.draw(canvas);
        }

        for (Bullet bullet : bullets) {
            bullet.draw(canvas);
        }

        joystick.draw(canvas);

        drawHUD(canvas); // Draw HUD
    }


    private void shoot() {

        Enemy closestEnemy = getClosestEnemy();

        if (closestEnemy == null)
            return;

        float dx = closestEnemy.getX() - player.getX();
        float dy = closestEnemy.getY() - player.getY();

        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance == 0)
            return;

        dx = dx / distance;
        dy = dy / distance;

        Bullet bullet = new Bullet(player.getX(), player.getY(), dx, dy, bulletDamage);

        bullets.add(bullet);
    }


    private void updateBullets(float deltaTime) {

        for (int i = bullets.size() - 1; i >= 0; i--) {

            Bullet bullet = bullets.get(i);

            bullet.update(deltaTime);

            if (bullet.isOutOfBounds(width, height)) {
                bullets.remove(i);
                continue;
            }

            for (int j = enemies.size() - 1; j >= 0; j--) {

                Enemy enemy = enemies.get(j);

                if (bullet.bulletHit(enemy)) {

                    enemy.takeDamage(bullet.getDamage());

                    bullets.remove(i);

                    if (enemy.isDead()) {
                        enemies.remove(j);
                    }

                    break;
                }
            }
        }
    }


    private Enemy getClosestEnemy() {

        Enemy closest = null;

        float minDistance = Float.MAX_VALUE;

        for (Enemy enemy : enemies) {

            float dx = enemy.getX() - player.getX();
            float dy = enemy.getY() - player.getY();

            float distance = (float) Math.sqrt(dx * dx + dy * dy);

            if (distance < minDistance) {
                minDistance = distance;
                closest = enemy;
            }
        }

        return closest;
    }


    private void updatePlayerDamage(float deltaTime) {

        damageTimer = Math.max(0, damageTimer - deltaTime);

        if (damageTimer > 0)
            return;

        for (Enemy enemy : enemies) {

            if (enemy.hitsPlayer(player)) {

                player.takeDamage(10); // Damage player

                damageTimer = damageCooldown;

                break;
            }
        }
    }


    private void drawHUD(Canvas canvas) {

        if (player == null)
            return;

        hudPaint.setColor(Color.WHITE);
        hudPaint.setTextSize(45);

        canvas.drawText(
                "HP: " + player.getHealth(),
                40, 140, hudPaint
        );

        canvas.drawText(
                "LEVEL: " + levelManager.getLevel(),
                40, 210, hudPaint
        );

        if (player.isDead()) {

            hudPaint.setColor(Color.RED);
            hudPaint.setTextSize(70);

            hudPaint.setTextAlign(Paint.Align.CENTER);

            canvas.drawText(
                    "GAME OVER",
                    width / 2f,
                    height / 2f,
                    hudPaint
            );

            hudPaint.setTextAlign(Paint.Align.LEFT);
        }
    }


    private void updateLevel(float deltaTime) {

        if (player.isDead() || choosingAbility)
            return;

        if (enemies.isEmpty()) {

            levelClearTimer += deltaTime;

            if (levelClearTimer >= 1f) {

                choosingAbility = true;

                joystick.stop();

                ArrayList<Ability> abilities = abilityManager.getRandomAbilities();

                abilityListener.onAbilitySelection(abilities);
            }

        }
        else {
            levelClearTimer = 0;
        }
    }


    private void startNextLevel() {

        levelManager.nextLevel();

        enemies = levelManager.createEnemies(width, height);

        bullets.clear();

        player.setPosition(width / 2f, height * 0.8f);

        shootTimer = 0;
        damageTimer = 0;
        levelClearTimer = 0;
    }


    private void applyAbility(Ability ability) {

        switch (ability) {

            case ATTACK_SPEED:
                shootCooldown = Math.max(0.15f, shootCooldown * 0.8f);
                break;

            case DAMAGE_BOOST:
                bulletDamage += 10;
                break;

            case SPEED_BOOST:
                player.increaseSpeed(100);
                break;

            case HEAL:
                player.heal(30);
                break;

            case EXTRA_PROJECTILE:
                projectileCount = Math.min(3, projectileCount + 1);
                break;
        }
    }


    public void selectAbility(Ability ability) {

        if (!choosingAbility)
            return;

        applyAbility(ability);

        startNextLevel();

        choosingAbility = false;
    }


    public void startJoystick(float x, float y) {
        joystick.start(x, y);
    }


    public void moveJoystick(float x, float y) {
        joystick.update(x, y);
    }


    public void stopJoystick() {
        joystick.stop();
    }


    public boolean isChoosingAbility() {
        return choosingAbility;
    }
}