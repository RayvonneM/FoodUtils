package com.FoodUtils;

import com.FoodUtils.enums.HealDisplayMode;
import java.awt.Color;

final class ConsumableLabel
{
    final String text;
    final Color color;
    final String second;
    final Color secondColor;

    private ConsumableLabel(String text, Color color)
    {
        this(text, color, "", color);
    }

    private ConsumableLabel(String text, Color color, String second, Color secondColor)
    {
        this.text = text;
        this.color = color;
        this.second = second;
        this.secondColor = secondColor;
    }

    static ConsumableLabel potion(PotionData.PotionInfo info, FoodUtilsConfig config)
    {
        if (info.isGradual)
        {
            return new ConsumableLabel("~" + info.baseBoost, config.gradualPotionColor());
        }
        String text = amount(config.healDisplayMode(), info.baseBoost, info.effectiveBoost);
        return new ConsumableLabel(text, color(config, info.effectiveBoost, info.hasWaste));
    }

    static ConsumableLabel food(FoodData.FoodInfo info, FoodUtilsConfig config)
    {
        Color overall = color(config, info.effectiveHeal, info.effectiveHeal < info.baseHeal);
        if (info.delayedHeal > 0)
        {
            Color first = color(config, info.effectiveImmediate(), info.effectiveImmediate() < info.immediateHeal);
            Color second = color(config, info.effectiveDelayed(), info.effectiveDelayed() < info.delayedHeal);
            switch (config.delayedDisplayMode())
            {
                case BASE:
                    return new ConsumableLabel("+" + info.immediateHeal, first);
                case DELAYED:
                    return new ConsumableLabel("+" + info.delayedHeal, second);
                case DUAL:
                    if (config.multiColorDelayed())
                    {
                        return new ConsumableLabel("+" + info.immediateHeal, first, "-" + info.delayedHeal, second);
                    }
                    return new ConsumableLabel("+" + info.immediateHeal + "-" + info.delayedHeal, overall);
            }
        }

        HealDisplayMode mode = config.healDisplayMode();
        String text;
        if (info.minBase != info.baseHeal)
        {
            String base = range(info.minBase, info.baseHeal);
            String effective = range(info.minEffective, info.effectiveHeal);
            text = "+" + (mode == HealDisplayMode.BASE ? base : effective);
            if (mode == HealDisplayMode.BOTH && !base.equals(effective))
            {
                text += "/" + info.baseHeal;
            }
        }
        else
        {
            text = amount(mode, info.baseHeal, info.effectiveHeal);
        }
        return new ConsumableLabel(info.estimate ? text + "?" : text, overall);
    }

    private static String range(int low, int high)
    {
        return low == high ? Integer.toString(high) : low + "~" + high;
    }

    private static String amount(HealDisplayMode mode, int base, int effective)
    {
        if (mode == HealDisplayMode.BASE) return "+" + base;
        if (mode == HealDisplayMode.EFFECTIVE) return "+" + effective;
        return "+" + effective + "/" + base;
    }

    private static Color color(FoodUtilsConfig config, int effective, boolean hasWaste)
    {
        if (!config.colorForWaste()) return config.fullValueColor();
        if (effective == 0) return config.noHealColor();
        return hasWaste ? config.wasteColor() : config.fullValueColor();
    }
}
