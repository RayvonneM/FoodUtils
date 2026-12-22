package com.FoodUtils.FoodHealRules;

public class AnglerFishHealRule implements HealRule  {

    public int itemBaseHealAmount(int baseHp)
    {
        // RuneLite's food.Anglerfish uses these same five Hitpoints brackets.
        int bonus;
        if (baseHp < 25) bonus = 2;
        else if (baseHp < 50) bonus = 4;
        else if (baseHp < 75) bonus = 6;
        else if (baseHp < 93) bonus = 8;
        else bonus = 13;

        return Math.min(22, baseHp / 10 + bonus);
    }

    public int allowedMaxHp(int baseHp)
    {
        // Angler overheal cap is "baseHp + baseHeal"
        return baseHp + itemBaseHealAmount(baseHp);
    }
}
