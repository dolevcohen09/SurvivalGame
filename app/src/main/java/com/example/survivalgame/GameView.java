package com.example.survivalgame;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;
import android.view.MotionEvent;

public class GameView extends View {

    private GameEngine gameEngine;

    private long lastTime = 0;


    public GameView(Context context, GameEngine gameEngine) {

        super(context);

        this.gameEngine = gameEngine;
    }


    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {

        super.onSizeChanged(w, h, oldw, oldh);

        gameEngine.initialize(w, h);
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
        gameEngine.update(deltaTime);

        // Draw game
        gameEngine.draw(canvas);

        // Request next frame
        postInvalidateOnAnimation();
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if (gameEngine.isChoosingAbility())
            return true;

        switch (event.getActionMasked()) {

            case MotionEvent.ACTION_DOWN:
                gameEngine.startJoystick(event.getX(), event.getY());
                break;

            case MotionEvent.ACTION_MOVE:
                gameEngine.moveJoystick(event.getX(), event.getY());
                break;

            case MotionEvent.ACTION_UP:
                gameEngine.stopJoystick();
                performClick();
                break;

            case MotionEvent.ACTION_CANCEL:
                gameEngine.stopJoystick();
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