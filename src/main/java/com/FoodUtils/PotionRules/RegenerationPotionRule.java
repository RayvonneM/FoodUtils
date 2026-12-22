package com.FoodUtils.PotionRules;

public class RegenerationPotionRule implements PotionRule
{
    @Override
    public int totalRestore()
    {
        // One point per 12 ticks for 8 minutes (800 ticks).
        return 66;
    }
}
