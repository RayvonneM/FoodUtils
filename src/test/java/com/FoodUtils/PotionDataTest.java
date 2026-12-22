package com.FoodUtils;

import net.runelite.api.gameval.ItemID;
import net.runelite.client.plugins.itemstats.StatChange;
import net.runelite.client.plugins.itemstats.stats.Stat;
import net.runelite.client.plugins.itemstats.stats.Stats;
import org.junit.Test;

import static org.junit.Assert.*;

public class PotionDataTest
{
    private final FoodUtilsConfig config = new FoodUtilsConfig() {};

    @Test
    public void fullPrayerGivesNoGain()
    {
        PotionData.PotionInfo info = prayerRestore(0);
        assertEquals(33, info.baseBoost);
        assertEquals(0, info.effectiveBoost);
        assertEquals(config.noHealColor(), ConsumableLabel.potion(info, config).color);
    }

    @Test
    public void partialPrayerRestoreUsesWasteColor()
    {
        PotionData.PotionInfo info = prayerRestore(9);
        assertEquals(33, info.baseBoost);
        assertEquals(9, info.effectiveBoost);
        assertEquals(config.wasteColor(), ConsumableLabel.potion(info, config).color);
    }

    @Test
    public void fullDoseUsesFullValueColor()
    {
        PotionData.PotionInfo info = prayerRestore(33);
        assertEquals(33, info.effectiveBoost);
        assertEquals(config.fullValueColor(), ConsumableLabel.potion(info, config).color);
    }

    @Test
    public void disablingWasteColorsKeepsTheCappedAmount()
    {
        FoodUtilsConfig disabled = new FoodUtilsConfig()
        {
            @Override
            public boolean colorForWaste() { return false; }
        };
        PotionData.PotionInfo info = prayerRestore(9);
        assertEquals(9, info.effectiveBoost);
        assertEquals(disabled.fullValueColor(), ConsumableLabel.potion(info, disabled).color);
    }

    @Test
    public void multiStatRestoreKeepsBothValuesFromTheStrongestSupportedEffect()
    {
        PotionData.PotionInfo info = calculate(ItemID._4DOSE2RESTORE, change(Stats.ATTACK, 25, 20),
                change(Stats.PRAYER, 32, 5), change(Stats.COOKING, 40, 40));
        assertEquals(32, info.baseBoost);
        assertEquals(5, info.effectiveBoost);
    }

    @Test
    public void blockedItemsAndNonBoostsAreIgnored()
    {
        assertNull(calculate(ItemID.BLUEFIN, change(Stats.PRAYER, 3, 3)));
        assertNull(calculate(ItemID._4DOSE2RESTORE, change(Stats.ATTACK, -5, -5)));
    }

    private static PotionData.PotionInfo prayerRestore(int relative)
    {
        return calculate(ItemID._4DOSEPRAYERRESTORE, change(Stats.PRAYER, 33, relative));
    }

    @Test
    public void partialSuperCombatShowsUsefulGainButReportsSomeWaste()
    {
        StatChange capped = change(Stats.ATTACK, 19, 0);
        StatChange useful = change(Stats.STRENGTH, 19, 19);
        for (StatChange[] effects : new StatChange[][] {{capped, useful}, {useful, capped}})
        {
            PotionData.PotionInfo info = calculate(ItemID._4DOSE2COMBAT, effects);
            assertEquals(19, info.effectiveBoost);
            assertEquals(config.wasteColor(), ConsumableLabel.potion(info, config).color);
        }
    }

    @Test
    public void cappedLargerEffectDoesNotHideSmallerGain()
    {
        PotionData.PotionInfo info = calculate(ItemID._4DOSEANCIENTBREW,
                change(Stats.PRAYER, 11, 0), change(Stats.MAGIC, 6, 6));
        assertEquals(6, info.baseBoost);
        assertEquals(6, info.effectiveBoost);
        assertTrue(info.hasWaste);
    }

    @Test
    public void brewPreservesFullDoseWhenRuneLiteReportsCappedPrayerBase()
    {
        for (int id : new int[]{ItemID._4DOSEANCIENTBREW, ItemID._1DOSEFORGOTTENBREW, ItemID.BRUTAL_1DOSEANCIENTBREW})
        {
            PotionData.PotionInfo info = calculate(id, change(Stats.PRAYER, 4, 4), change(Stats.MAGIC, 6, 6));
            assertEquals(11, info.baseBoost);
            assertEquals(4, info.effectiveBoost);
            assertTrue(info.hasWaste);
        }
    }

    @Test
    public void superCombatColorConsidersAllBoosts()
    {
        PotionData.PotionInfo capped = calculate(ItemID._4DOSE2COMBAT,
                change(Stats.ATTACK, 19, 0), change(Stats.STRENGTH, 19, 0));
        assertEquals(config.noHealColor(), ConsumableLabel.potion(capped, config).color);
        PotionData.PotionInfo full = calculate(ItemID._4DOSE2COMBAT,
                change(Stats.ATTACK, 19, 19), change(Stats.STRENGTH, 19, 19));
        assertEquals(config.fullValueColor(), ConsumableLabel.potion(full, config).color);
    }

    @Test
    public void hpCannotWinBoostSelection()
    {
        PotionData.PotionInfo boost = calculate(ItemID.SUMMER_PIE,
                change(Stats.HITPOINTS, 11, 0), change(Stats.AGILITY, 5, 5));
        assertEquals(5, boost.baseBoost);
        assertFalse(boost.hasWaste);
        assertNull(calculate(ItemID.SHARK, change(Stats.HITPOINTS, 20, 20)));
        assertNull(calculate(ItemID._4DOSE1ENERGY, change(Stats.RUN_ENERGY, 15, 15)));
    }

    @Test
    public void allRegenerationDosesShowScheduledTotal()
    {
        for (int id : new int[]{ItemID._4DOSE1PRAYER_REGENERATION, ItemID._3DOSE1PRAYER_REGENERATION,
                ItemID._2DOSE1PRAYER_REGENERATION, ItemID._1DOSE1PRAYER_REGENERATION})
        {
            ConsumableLabel label = ConsumableLabel.potion(calculate(id), config);
            assertEquals("~66", label.text);
            assertEquals(config.gradualPotionColor(), label.color);
        }
    }

    private static PotionData.PotionInfo calculate(int id, StatChange... changes)
    {
        return new PotionData(new PotionRuleData()).calculate(id, changes, 99);
    }

    private static StatChange change(Stat stat, int theoretical, int relative)
    {
        StatChange change = new StatChange();
        change.setStat(stat);
        change.setTheoretical(theoretical);
        change.setRelative(relative);
        return change;
    }
}
