package com.example.survivalgame;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

public class AbilityManager {

    public ArrayList<Ability> getRandomAbilities() {

        ArrayList<Ability> abilities = new ArrayList<>(
                Arrays.asList(Ability.values())
        );

        Collections.shuffle(abilities);

        return new ArrayList<>(abilities.subList(0, 3));
    }
}