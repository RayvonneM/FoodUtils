package com.FoodUtils;

import java.util.Set;
import net.runelite.api.gameval.ItemID;

final class ConsumableExclusions
{
    private ConsumableExclusions() {}

    // Suppress both displays until these special effects can be represented accurately.
    private static final Set<Integer> EXCLUDED = Set.of(
            ItemID.TOA_SUPPLY_HEAL_OVERTIME_1, ItemID.TOA_SUPPLY_HEAL_OVERTIME_2,
            ItemID.TOA_HONEY_LOCUST,
            ItemID.TOA_SUPPLY_PANICHEAL_1, ItemID.TOA_SUPPLY_PANICHEAL_2,
            ItemID.TOA_SUPPLY_HEAL_1, ItemID.TOA_SUPPLY_HEAL_2,
            ItemID.TOA_SUPPLY_HEAL_3, ItemID.TOA_SUPPLY_HEAL_4,
            ItemID.TOA_SUPPLY_PRAYER_OVERTIME_1, ItemID.TOA_SUPPLY_PRAYER_OVERTIME_2,
            ItemID._1DOSESTATRENEWAL, ItemID._2DOSESTATRENEWAL,
            ItemID._3DOSESTATRENEWAL, ItemID._4DOSESTATRENEWAL);

    static boolean blocked(int itemId)
    {
        return EXCLUDED.contains(itemId);
    }
}
