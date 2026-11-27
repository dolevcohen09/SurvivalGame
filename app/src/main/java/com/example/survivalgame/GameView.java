package com.example.survivalgame;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.View;
import android.view.MotionEvent;
import java.util.ArrayList;
import android.graphics.Paint;
import androidx.appcompat.app.AlertDialog;

public class GameView extends View {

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

    private long lastTime = 0;

    private int bulletDamage = 25;

    private Paint hudPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private boolean choosingAbility = false;

    private AbilityManager abilityManager = new AbilityManager();

    private int projectileCount = 1;
    private float spreadAngle = 10f;


    public GameView(Context context) {
        super(context);

        joystick = new Joystick();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {

        super.onSizeChanged(w, h, oldw, oldh);

        if (player == null && w > 0 && h > 0) {

            player = new Player(w / 2f, h * 0.8f);

            enemies = levelManager.createEnemies(w, h);
        }
    }

    private void update(float deltaTime) {

        if (player == null || player.isDead() || choosingAbility)
            return;

        player.move(joystick.getDx(), joystick.getDy(), deltaTime, getWidth(), getHeight());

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

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        // Update time
        long currentTime = System.nanoTime();
        float deltaTime = 0;
        if (lastTime != 0) {
            deltaTime = (currentTime - lastTime) / 1_000_000_000f;
        }
        lastTime = currentTime;
        deltaTime = Math.min(deltaTime, 0.05f);

        // Update game
        update(deltaTime);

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

        // Request next frame
        postInvalidateOnAnimation();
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

            if (bullet.isOutOfBounds(getWidth(), getHeight())) {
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
                    getWidth() / 2f,
                    getHeight() / 2f,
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

                    post(() -> showAbilitySelection()); // not sure if this is the best way to do this
                }

            }
            else {
                levelClearTimer = 0;
            }
    }



    private void startNextLevel() {

        levelManager.nextLevel();

        enemies = levelManager.createEnemies(getWidth(), getHeight());

        bullets.clear();

        player.setPosition(getWidth() / 2f, getHeight() * 0.8f);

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


    private void showAbilitySelection() {

        ArrayList<Ability> abilities = abilityManager.getRandomAbilities();

        String[] names = new String[abilities.size()];

        for (int i = 0; i < abilities.size(); i++) {
            names[i] = abilities.get(i).name();
        }

        new AlertDialog.Builder(getContext()).setTitle("Choose an ability").setItems(names, (dialog, which) -> {

                    Ability selected = abilities.get(which);

                    applyAbility(selected);

                    startNextLevel();

                    choosingAbility = false;

                })
                .setCancelable(false)
                .show();
    }



    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if (choosingAbility)
            return true;

        switch (event.getActionMasked()) {

            case MotionEvent.ACTION_DOWN:
                joystick.start(event.getX(), event.getY());
                break;

            case MotionEvent.ACTION_MOVE:
                joystick.update(event.getX(), event.getY());
                break;

            case MotionEvent.ACTION_UP:
                joystick.stop();
                performClick();
                break;

            case MotionEvent.ACTION_CANCEL:
                joystick.stop();
                break;
        }

        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }
}