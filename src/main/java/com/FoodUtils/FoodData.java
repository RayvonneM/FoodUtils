package com.FoodUtils;

import com.FoodUtils.FoodHealRules.DelayedHealRule;
import com.FoodUtils.FoodHealRules.HealRule;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.plugins.itemstats.RangeStatChange;
import net.runelite.client.plugins.itemstats.StatChange;
import net.runelite.client.plugins.itemstats.stats.Stats;

@Singleton
public final class FoodData
{
    static final class FoodInfo
    {
        final int minBase;
        final int baseHeal;
        final int minEffective;
        final int effectiveHeal;
        final int immediateHeal;
        final int delayedHeal;
        final boolean estimate;

        private FoodInfo(int minBase, int base, int minEffective, int effective, int delayed, boolean estimate)
        {
            this.minBase = minBase;
            this.baseHeal = base;
            this.minEffective = minEffective;
            this.effectiveHeal = effective;
            this.immediateHeal = base - delayed;
            this.delayedHeal = delayed;
            this.estimate = estimate;
        }

        int effectiveImmediate()
        {
            return Math.min(immediateHeal, effectiveHeal);
        }

        int effectiveDelayed()
        {
            return effectiveHeal - effectiveImmediate();
        }

        static FoodInfo capped(int min, int max, int room, int delayed, boolean estimate)
        {
            int available = Math.max(0, room);
            return new FoodInfo(min, max, Math.min(min, available), Math.min(max, available), delayed, estimate);
        }
    }

    private final FoodRuleData rules;

    @Inject
    public FoodData(FoodRuleData rules)
    {
        this.rules = rules;
    }

    FoodInfo calculate(int itemId, int baseHp, int currentHp, StatChange[] changes)
    {
        HealRule rule = rules.getRuleForItemId(itemId);
        if (rule != null)
        {
            int base = rule.itemBaseHealAmount(baseHp);
            int delayed = rule instanceof DelayedHealRule ? ((DelayedHealRule) rule).delayedHeal : 0;
            int maxHp = rule.allowedMaxHp(baseHp);
            return FoodInfo.capped(base, base, maxHp - currentHp, delayed, false);
        }

        int room = baseHp - currentHp;
        switch (itemId)
        {
            case ItemID.KEBAB:
            case ItemID.VARLAMORIAN_KEBAB:
                // Both have a no-heal roll and an exceptional 7 + 24% roll.
                return FoodInfo.capped(0, 7 + baseHp * 24 / 100, room, 0, false);
            case ItemID.SUPER_KEBAB:
                // The Wiki lists the most likely result, not a guaranteed heal.
                int likely = 3 + baseHp * 7 / 100;
                return FoodInfo.capped(likely, likely, room, 0, true);
            case ItemID.UGTHANKI_KEBAB_BAD:
                return FoodInfo.capped(0, 9, room, 0, false);
            default:
                break;
        }

        // Use the actual gain reported by RuneLite so overhealing survives the fallback.
        // All supported two-stage Hunter foods have explicit rules above.
        for (StatChange change : changes)
        {
            if (change == null || !Stats.HITPOINTS.equals(change.getStat()) || change.getTheoretical() <= 0)
            {
                continue;
            }

            int base = change.getTheoretical();
            int gain = Math.max(0, change.getRelative());
            if (change instanceof RangeStatChange)
            {
                RangeStatChange range = (RangeStatChange) change;
                return new FoodInfo(Math.max(0, range.getMinTheoretical()), base,
                        Math.max(0, range.getMinRelative()), gain, 0, false);
            }
            return new FoodInfo(base, base, gain, gain, 0, false);
        }
        return null;
    }
}
