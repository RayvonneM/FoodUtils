package com.FoodUtils;

import com.FoodUtils.FoodHealRules.*;
import net.runelite.api.gameval.ItemID;
import com.google.inject.Inject;
import javax.inject.Singleton;
import java.util.HashMap;
import java.util.Map;

@Singleton
public class FoodRuleData
{
    private final Map<Integer, HealRule> RULES = new HashMap<>();
    @Inject
    public FoodRuleData()
    {
        populateRuleMap();


    }
    public HealRule getRuleForItemId(int itemId){

        return RULES.get(itemId);
    }

    private void addRule(HealRule rule, int... itemIds)
    {
        for (int id : itemIds)
        {
            RULES.put(id, rule);
        }
    }

    private void addHeal(int itemHealAmount, int... itemIds)
    {
        addRule(new FixedItemHealRule(itemHealAmount), itemIds);
    }

    private void addPercentCeil(double pct, int flat, int... itemIds)
    {
        addRule(new PercentageItemHealRule(pct,flat), itemIds);
    }

    private void addPercentFloor(double pct, int flat, int... itemIds)
    {
        addRule(new PercentageFloorItemHealRule(pct, flat), itemIds);
    }

    private void addBrewStyle(double pct, int flat, int... itemIds)
    {
        addRule(new BrewHealRule(pct,flat), itemIds);
    }

    private void addAnglerfish(int... itemIds)
    {
        addRule(new AnglerFishHealRule(), itemIds);
    }

    private void addHaddock(int... itemIds)
    {
        addRule(new HaddockHealRule(), itemIds);
    }

    private void addDelayedHeal(int immediateHeal, int delayedHeal, int... itemIds)
    {
        addRule(new DelayedHealRule(immediateHeal, delayedHeal), itemIds);
    }


    private void populateRuleMap()
    {


        // The Wiki tables differ at exact multiples. A basket shows one berry.
        addPercentFloor(0.05, 1, ItemID.WATERMELON_SLICE);
        addPercentCeil(0.06, 0,
                ItemID.STRAWBERRY,
                ItemID.BASKET_STRAWBERRY_1,
                ItemID.BASKET_STRAWBERRY_2,
                ItemID.BASKET_STRAWBERRY_3,
                ItemID.BASKET_STRAWBERRY_4,
                ItemID.BASKET_STRAWBERRY_5
        );

        //Sarabrew style

        addBrewStyle(0.15, 2,
                ItemID._1DOSEPOTIONOFSARADOMIN,
                ItemID._2DOSEPOTIONOFSARADOMIN,
                ItemID._3DOSEPOTIONOFSARADOMIN,
                ItemID._4DOSEPOTIONOFSARADOMIN
        );
        //Angler
        addAnglerfish(
                ItemID.ANGLERFISH,
                ItemID.BLIGHTED_ANGLERFISH
        );

        //Haddock (18 HP, overheal scales with level up to +10)
        addHaddock(ItemID.HADDOCK);

        //Armadyl brew (floor(HP * 10%) + 2, overheal)
        addBrewStyle(0.10, 2,
                ItemID._4DOSEARMADYLBREW,
                ItemID._3DOSEARMADYLBREW,
                ItemID._2DOSEARMADYLBREW,
                ItemID._1DOSEARMADYLBREW
        );

        //Guthix rest (5 HP flat, +5 overheal — uses brew formula with 0% pct)
        addBrewStyle(0, 5,
                ItemID.CUP_GUTHIX_REST_4,
                ItemID.CUP_GUTHIX_REST_3,
                ItemID.CUP_GUTHIX_REST_2,
                ItemID.CUP_GUTHIX_REST_1
        );

        //Add Hunter Meats (delayed)
        addDelayedHeal(4, 4, ItemID.WILDKEBBIT_COOKED);
        addDelayedHeal(6, 5, ItemID.LARUPIA_COOKED);
        addDelayedHeal(7, 5, ItemID.BARBKEBBIT_COOKED);
        addDelayedHeal(8, 6, ItemID.GRAAHK_COOKED);
        addDelayedHeal(9, 8, ItemID.KYATT_COOKED);
        addDelayedHeal(11, 8, ItemID.FENNECFOX_COOKED);
        addDelayedHeal(13, 10, ItemID.DASHINGKEBBIT_COOKED);
        addDelayedHeal(12, 9, ItemID.ANTELOPESUN_COOKED);
        addDelayedHeal(14, 12, ItemID.ANTELOPEMOON_COOKED);

    }
}
