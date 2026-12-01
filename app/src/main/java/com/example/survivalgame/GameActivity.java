package com.example.survivalgame;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import java.util.ArrayList;

public class GameActivity extends AppCompatActivity {

    private GameView gameView;
    private GameEngine gameEngine;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        gameEngine = new GameEngine(this::showAbilitySelection);

        gameView = new GameView(this, gameEngine);

        setContentView(gameView);
    }


    private void showAbilitySelection(ArrayList<Ability> abilities) {

        gameView.post(() -> {

            if (isFinishing() || isDestroyed())
                return;

            String[] names = new String[abilities.size()];

            for (int i = 0; i < abilities.size(); i++) {
                names[i] = abilities.get(i).name();
            }

            new AlertDialog.Builder(this)
                    .setTitle("Choose an ability")
                    .setItems(names, (dialog, which) -> {

                        Ability selected = abilities.get(which);

                        gameEngine.selectAbility(selected);

                    })
                    .setCancelable(false)
                    .show();
        });
    }
}