package com.FoodUtils;
import com.FoodUtils.PotionRules.PotionRule;
import com.FoodUtils.PotionRules.RegenerationPotionRule;
import net.runelite.api.gameval.ItemID;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashMap;
import java.util.Map;

@Singleton
public class PotionRuleData {

    private final Map<Integer, PotionRule> RULES = new HashMap<>();
    @Inject
    public PotionRuleData(){

        populateRuleMap();

    }
    public PotionRule getRuleForItemId(int itemId){
        return RULES.get(itemId);
    }

    private void addRule(PotionRule rule, int... itemIds)
    {
        for (int id: itemIds)
        {
            RULES.put(id, rule);
        }
    }

    private void populateRuleMap()
    {
        // Prayer regeneration potion restores 66 prayer per dose gradually over 8 minutes
        addRule(new RegenerationPotionRule(),
                ItemID._4DOSE1PRAYER_REGENERATION,
                ItemID._3DOSE1PRAYER_REGENERATION,
                ItemID._2DOSE1PRAYER_REGENERATION,
                ItemID._1DOSE1PRAYER_REGENERATION);
    }
}
