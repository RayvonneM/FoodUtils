package com.FoodUtils;

import com.FoodUtils.enums.MixedConsumableMode;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.api.Skill;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.plugins.itemstats.Effect;
import net.runelite.client.plugins.itemstats.ItemStatChangesService;
import net.runelite.client.plugins.itemstats.StatChange;
import net.runelite.client.plugins.itemstats.StatsChanges;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

public class ConsumableOverlay extends WidgetItemOverlay
{
    private static final StatChange[] NO_CHANGES = new StatChange[0];
    private final Client client;
    private final FoodUtilsConfig config;
    private final ItemStatChangesService itemStats;
    private final FoodData foods;
    private final PotionData potions;

    @Inject
    public ConsumableOverlay(Client client, FoodUtilsConfig config, ItemStatChangesService itemStats,
                             FoodData foods, PotionData potions)
    {
        this.client = client;
        this.config = config;
        this.itemStats = itemStats;
        this.foods = foods;
        this.potions = potions;
        showOnInventory();
    }

    @Override
    public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem item)
    {
        if (graphics == null || item == null) return;
        Rectangle bounds = item.getCanvasBounds();
        if (bounds == null) return;
        if (config.onlyShowOnHover())
        {
            Point mouse = client.getMouseCanvasPosition();
            if (!bounds.contains(mouse.getX(), mouse.getY())) return;
        }

        ConsumableLabel label = labelFor(itemId);
        if (label != null) drawLabel(graphics, bounds, label);
    }

    void drawLabel(Graphics2D graphics, Rectangle bounds, ConsumableLabel label)
    {
        if (bounds.width <= 4) return;
        Font oldFont = graphics.getFont();
        Color oldColor = graphics.getColor();
        AffineTransform oldTransform = graphics.getTransform();
        try
        {
            graphics.setFont(oldFont.deriveFont((float) config.fontSize()));
            FontMetrics fm = graphics.getFontMetrics();
            int firstWidth = fm.stringWidth(label.text);
            int naturalWidth = firstWidth + fm.stringWidth(label.second);
            // Keep long ranges and split heals inside one item without shrinking their height.
            int width = Math.min(naturalWidth, bounds.width - 4);
            int x = getX(bounds, width) + config.xOffset();
            int y = getY(bounds, fm) + config.yOffset();
            graphics.translate(x, y);
            if (naturalWidth > width) graphics.scale((double) width / naturalWidth, 1);
            draw(graphics, label.text, label.color, 0, 0);
            if (!label.second.isEmpty())
            {
                draw(graphics, label.second, label.secondColor, firstWidth, 0);
            }
        }
        finally
        {
            graphics.setTransform(oldTransform);
            graphics.setFont(oldFont);
            graphics.setColor(oldColor);
        }
    }

    ConsumableLabel labelFor(int itemId)
    {
        if (ConsumableExclusions.blocked(itemId)) return null;

        // Resolve the effect once, even when the item both heals and boosts.
        Effect effect = itemStats.getItemStatChanges(itemId);
        StatsChanges result = effect == null ? null : effect.calculate(client);
        StatChange[] changes = result == null || result.getStatChanges() == null
                ? NO_CHANGES : result.getStatChanges();

        PotionData.PotionInfo potion = config.showPotions()
                ? potions.calculate(itemId, changes, client.getRealSkillLevel(Skill.PRAYER)) : null;
        if (potion != null && config.mixedConsumableMode() == MixedConsumableMode.BOOST)
        {
            return ConsumableLabel.potion(potion, config);
        }

        FoodData.FoodInfo food = foods.calculate(itemId, client.getRealSkillLevel(Skill.HITPOINTS),
                client.getBoostedSkillLevel(Skill.HITPOINTS), changes);
        if (food != null) return ConsumableLabel.food(food, config);
        return potion == null ? null : ConsumableLabel.potion(potion, config);
    }

    private void draw(Graphics2D graphics, String text, Color color, int x, int y)
    {
        if (config.shadow())
        {
            graphics.setColor(Color.BLACK);
            graphics.drawString(text, x + 1, y + 1);
        }
        graphics.setColor(color);
        graphics.drawString(text, x, y);
    }

    private int getX(Rectangle bounds, int textWidth)
    {
        switch (config.textPosition())
        {
            case TOP_LEFT:
            case MIDDLE_LEFT:
            case BOTTOM_LEFT:
                return bounds.x + 2;
            case TOP_RIGHT:
            case MIDDLE_RIGHT:
            case BOTTOM_RIGHT:
            default:
                return bounds.x + bounds.width - textWidth - 2;
        }
    }

    private int getY(Rectangle bounds, FontMetrics fm)
    {
        switch (config.textPosition())
        {
            case TOP_LEFT:
            case TOP_RIGHT:
                return bounds.y + Math.max(12, fm.getAscent());
            case MIDDLE_LEFT:
            case MIDDLE_RIGHT:
                return bounds.y + (bounds.height / 2) + (fm.getAscent() / 2) - 2;
            case BOTTOM_LEFT:
            case BOTTOM_RIGHT:
            default:
                return bounds.y + bounds.height - 2;
        }
    }
}
