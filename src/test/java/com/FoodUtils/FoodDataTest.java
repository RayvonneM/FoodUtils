package com.FoodUtils;

import com.FoodUtils.enums.DelayedDisplayMode;
import com.FoodUtils.enums.HealDisplayMode;
import com.FoodUtils.enums.TextPosition;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.plugins.itemstats.RangeStatChange;
import net.runelite.client.plugins.itemstats.StatChange;
import net.runelite.client.plugins.itemstats.stats.Stats;
import org.junit.Test;

import static org.junit.Assert.*;

public class FoodDataTest
{
    private static final StatChange[] NONE = new StatChange[0];
    private final FoodData foods = new FoodData(new FoodRuleData());
    private final FoodUtilsConfig defaults = new FoodUtilsConfig() {};

    private FoodData.FoodInfo food(int item, int hp, int current)
    {
        return foods.calculate(item, hp, current, NONE);
    }

    @Test
    public void anglerfishMatchWikiTableAcrossAllLevels()
    {
        int[] starts = {10, 20, 25, 30, 40, 50, 60, 70, 75, 80, 90, 93};
        int[] values = {3, 4, 6, 7, 8, 11, 12, 13, 15, 16, 17, 22};
        for (int hp = 10, index = 0; hp <= 99; hp++)
        {
            if (index + 1 < starts.length && hp == starts[index + 1]) index++;
            for (int fish : new int[]{ItemID.ANGLERFISH, ItemID.BLIGHTED_ANGLERFISH})
            {
                assertEquals("HP " + hp, values[index], food(fish, hp, hp).effectiveHeal);
                assertEquals(0, food(fish, hp, hp + values[index]).effectiveHeal);
            }
        }
    }

    @Test
    public void fruitMatchesWikiBreakpoints()
    {
        for (int hp = 10; hp <= 99; hp++)
        {
            int berry = hp <= 16 ? 1 : hp <= 33 ? 2 : hp <= 50 ? 3 : hp <= 66 ? 4 : hp <= 83 ? 5 : 6;
            for (int id : new int[]{ItemID.STRAWBERRY, ItemID.BASKET_STRAWBERRY_1, ItemID.BASKET_STRAWBERRY_2,
                    ItemID.BASKET_STRAWBERRY_3, ItemID.BASKET_STRAWBERRY_4, ItemID.BASKET_STRAWBERRY_5})
            {
                assertEquals(berry, food(id, hp, 1).baseHeal);
                assertEquals(0, food(id, hp, hp).effectiveHeal);
            }
            assertEquals(1 + hp / 20, food(ItemID.WATERMELON_SLICE, hp, 1).baseHeal);
        }
    }

    @Test
    public void overhealCapsApplyAtAndAboveFullHealth()
    {
        for (int hp = 10; hp <= 99; hp++)
        {
            assertEquals(Math.min(hp / 5, 10), food(ItemID.HADDOCK, hp, hp).effectiveHeal);
            assertEquals(2 + hp * 15 / 100, food(ItemID._4DOSEPOTIONOFSARADOMIN, hp, hp).effectiveHeal);
            assertEquals(2 + hp / 10, food(ItemID._4DOSEARMADYLBREW, hp, hp).effectiveHeal);
        }
        assertEquals(1, food(ItemID.HADDOCK, 99, 108).effectiveHeal);
        assertEquals(0, food(ItemID.HADDOCK, 99, 110).effectiveHeal);
        assertEquals(3, food(ItemID.CUP_GUTHIX_REST_1, 99, 101).effectiveHeal);
    }

    @Test
    public void fallbackHonorsRuneLiteOverheal()
    {
        StatChange change = new StatChange();
        change.setStat(Stats.HITPOINTS);
        change.setTheoretical(16);
        change.setRelative(12);
        FoodData.FoodInfo result = foods.calculate(ItemID.VAMPYRIUM_SLIMY_POTION_1,
                99, 103, new StatChange[]{change});
        assertEquals(12, result.effectiveHeal);
    }

    @Test
    public void fishLabelsUseNormalOverhealCaps()
    {
        for (int id : new int[]{ItemID.ANGLERFISH, ItemID.BLIGHTED_ANGLERFISH})
        {
            assertEquals("+22/22", ConsumableLabel.food(food(id, 99, 99), defaults).text);
        }
        assertEquals("+10/18", ConsumableLabel.food(food(ItemID.HADDOCK, 99, 99), defaults).text);
    }

    @Test
    public void hunterMeatColorsFollowOnlyTheDisplayedPortion()
    {
        FoodData.FoodInfo meat = food(ItemID.ANTELOPEMOON_COOKED, 99, 85);
        ConsumableLabel dual = ConsumableLabel.food(meat, defaults);
        assertEquals(defaults.fullValueColor(), dual.color);
        assertEquals(defaults.noHealColor(), dual.secondColor);
        FoodUtilsConfig immediate = new FoodUtilsConfig() {
            @Override public DelayedDisplayMode delayedDisplayMode() { return DelayedDisplayMode.BASE; }
        };
        FoodUtilsConfig delayed = new FoodUtilsConfig() {
            @Override public DelayedDisplayMode delayedDisplayMode() { return DelayedDisplayMode.DELAYED; }
        };
        FoodUtilsConfig combined = new FoodUtilsConfig() {
            @Override public boolean multiColorDelayed() { return false; }
        };
        assertEquals(defaults.fullValueColor(), ConsumableLabel.food(meat, immediate).color);
        assertEquals(defaults.noHealColor(), ConsumableLabel.food(meat, delayed).color);
        assertEquals(defaults.wasteColor(), ConsumableLabel.food(meat, combined).color);
        assertEquals(defaults.wasteColor(), ConsumableLabel.food(food(ItemID.ANTELOPEMOON_COOKED, 99, 80), delayed).color);
    }

    @Test
    public void purpleSweetsKeepTheMinimumAndCapTheMaximum()
    {
        RangeStatChange range = new RangeStatChange();
        range.setStat(Stats.HITPOINTS);
        range.setMinTheoretical(1);
        range.setTheoretical(3);
        range.setMinRelative(1);
        range.setRelative(2);
        FoodData.FoodInfo info = foods.calculate(ItemID.TRAIL_SWEETS, 99, 97, new StatChange[]{range});
        assertEquals("+1~2/3", ConsumableLabel.food(info, defaults).text);
        assertEquals(defaults.wasteColor(), ConsumableLabel.food(info, defaults).color);
        FoodUtilsConfig base = new FoodUtilsConfig() {
            @Override public HealDisplayMode healDisplayMode() { return HealDisplayMode.BASE; }
        };
        assertEquals("+1~3", ConsumableLabel.food(info, base).text);
    }

    @Test
    public void kebabsDoNotPromiseTheBestOutcome()
    {
        for (int id : new int[]{ItemID.KEBAB, ItemID.VARLAMORIAN_KEBAB})
        {
            assertEquals("+0~30", ConsumableLabel.food(food(id, 99, 50), defaults).text);
            assertEquals(9, food(id, 10, 1).baseHeal);
        }
        assertTrue(food(ItemID.SUPER_KEBAB, 99, 50).estimate);
        assertEquals(9, food(ItemID.UGTHANKI_KEBAB_BAD, 99, 50).baseHeal);
    }

    @Test
    public void longLabelsFitEveryAnchorAndDoNotChangeTheNextDraw()
    {
        Rectangle slot = new Rectangle(20, 20, 32, 32);
        for (TextPosition anchor : TextPosition.values())
        {
            FoodUtilsConfig config = new FoodUtilsConfig() {
                @Override public TextPosition textPosition() { return anchor; }
            };
            ConsumableOverlay overlay = new ConsumableOverlay(null, config, null, foods, null);
            BufferedImage image = new BufferedImage(72, 72, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            try
            {
                Font font = graphics.getFont();
                graphics.setColor(Color.BLUE);
                overlay.drawLabel(graphics, slot, ConsumableLabel.food(food(ItemID.KEBAB, 99, 84), config));
                assertEquals(font, graphics.getFont());
                assertEquals(Color.BLUE, graphics.getColor());
                assertEquals(new AffineTransform(), graphics.getTransform());
            }
            finally
            {
                graphics.dispose();
            }
            int drawn = 0;
            for (int x = 0; x < image.getWidth(); x++)
            {
                for (int y = 0; y < image.getHeight(); y++)
                {
                    if (image.getRGB(x, y) == 0) continue;
                    assertTrue(anchor + " outside slot at " + x + "," + y, slot.contains(x, y));
                    drawn++;
                }
            }
            assertTrue(drawn > 0);
        }
    }

    @Test
    public void excludedItemsStopBeforeEitherOverlayCanRequestEffects()
    {
        ConsumableOverlay overlay = new ConsumableOverlay(null, defaults, id -> {
            throw new AssertionError("Unexpected lookup " + id);
        }, foods, new PotionData(new PotionRuleData()));
        for (int id : new int[]{ItemID.TOA_SUPPLY_HEAL_1, ItemID.TOA_SUPPLY_HEAL_2,
                ItemID.TOA_SUPPLY_HEAL_3, ItemID.TOA_SUPPLY_HEAL_4, ItemID.TOA_HONEY_LOCUST,
                ItemID.TOA_SUPPLY_HEAL_OVERTIME_1, ItemID.TOA_SUPPLY_HEAL_OVERTIME_2,
                ItemID.TOA_SUPPLY_PANICHEAL_1, ItemID.TOA_SUPPLY_PANICHEAL_2,
                ItemID.TOA_SUPPLY_PRAYER_OVERTIME_1, ItemID.TOA_SUPPLY_PRAYER_OVERTIME_2,
                ItemID._1DOSESTATRENEWAL, ItemID._2DOSESTATRENEWAL,
                ItemID._3DOSESTATRENEWAL, ItemID._4DOSESTATRENEWAL})
        {
            assertNull(overlay.labelFor(id));
        }
    }
}
