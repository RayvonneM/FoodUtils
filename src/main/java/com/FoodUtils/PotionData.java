package com.FoodUtils;

import com.FoodUtils.PotionRules.PotionRule;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.plugins.itemstats.RangeStatChange;
import net.runelite.client.plugins.itemstats.StatChange;
import net.runelite.client.plugins.itemstats.stats.Stat;
import net.runelite.client.plugins.itemstats.stats.Stats;

@Singleton
public final class PotionData
{
    // Keep the existing Agility support. Healing belongs to the food display.
    private static final Set<Stat> SUPPORTED_STATS = Set.of(
            Stats.ATTACK, Stats.STRENGTH, Stats.DEFENCE, Stats.RANGED,
            Stats.MAGIC, Stats.PRAYER, Stats.AGILITY);

    private static final Set<Integer> PRAYER_BOOST_BREWS = Set.of(
            ItemID._1DOSEANCIENTBREW, ItemID._2DOSEANCIENTBREW,
            ItemID._3DOSEANCIENTBREW, ItemID._4DOSEANCIENTBREW,
            ItemID.BRUTAL_1DOSEANCIENTBREW, ItemID.BRUTAL_2DOSEANCIENTBREW,
            ItemID._1DOSEFORGOTTENBREW, ItemID._2DOSEFORGOTTENBREW,
            ItemID._3DOSEFORGOTTENBREW, ItemID._4DOSEFORGOTTENBREW);

    public static final class PotionInfo
    {
        public final int baseBoost;
        public final int effectiveBoost;
        public final boolean isGradual;
        public final boolean hasWaste;

        private PotionInfo(int base, int effective, boolean gradual, boolean hasWaste)
        {
            this.baseBoost = base;
            this.effectiveBoost = effective;
            this.isGradual = gradual;
            this.hasWaste = hasWaste;
        }
    }

    private final PotionRuleData rules;

    @Inject
    public PotionData(PotionRuleData rules)
    {
        this.rules = rules;
    }

    PotionInfo calculate(int itemId, StatChange[] changes, int prayerLevel)
    {
        // Bluefin is intentionally displayed as food even in Boost mode.
        if (itemId == ItemID.BLUEFIN) return null;

        PotionRule rule = rules.getRuleForItemId(itemId);
        if (rule != null)
        {
            // Future Prayer use is unknown. Only the scheduled total is predictable.
            return new PotionInfo(rule.totalRestore(), 0, true, false);
        }

        int bestBase = 0;
        int bestGain = 0;
        boolean hasWaste = false;
        for (StatChange change : changes)
        {
            if (change == null || change.getStat() == null || !SUPPORTED_STATS.contains(change.getStat()))
            {
                continue;
            }

            int base = change.getTheoretical();
            // CappedStatBoost reduces even its theoretical amount near the Prayer cap.
            // Retain the uncapped dose for waste detection and RuneLite's actual gain.
            if (change.getStat() == Stats.PRAYER && PRAYER_BOOST_BREWS.contains(itemId))
            {
                base = 2 + prayerLevel / 10;
            }
            if (base <= 0) continue;

            // A random boost such as spicy stew can drain a skill instead.
            if (change instanceof RangeStatChange && ((RangeStatChange) change).getMinTheoretical() < 0)
            {
                continue;
            }

            int gain = Math.max(0, change.getRelative());
            hasWaste |= gain < base;

            // Prefer a usable effect, then the largest base, then the largest gain.
            boolean sameUsability = (gain > 0) == (bestGain > 0);
            if ((gain > 0 && bestGain == 0) ||
                    (sameUsability && (base > bestBase || (base == bestBase && gain > bestGain))))
            {
                bestBase = base;
                bestGain = gain;
            }
        }

        return bestBase == 0 ? null : new PotionInfo(bestBase, bestGain, false, hasWaste);
    }
}
